(function () {
  'use strict';

  if (window.__NTC__ && window.__NTC__._installed) {
    return;
  }

  const VIRTUAL_DEVICE_ID = 'virtual-text-cam';
  const VIRTUAL_GROUP_ID = 'virtual-text-cam-group';
  const VIRTUAL_MIC_ID = 'virtual-tts-mic';
  const VIRTUAL_MIC_GROUP = 'virtual-tts-mic-group';

  const CANVAS_W = 960;
  const CANVAS_H = 720;
  const TARGET_FPS = 30;
  const FRAME_MS = Math.round(1000 / TARGET_FPS);

  const THEMES = {
    dark: {
      bg: '#0B0F17',
      fg: '#FFFFFF',
      muted: '#94A3B8',
      border: '#1E293B',
      accent: '#22C55E'
    },
    light: {
      bg: '#FFFFFF',
      fg: '#000000',
      muted: '#4B5563',
      border: '#D1D5DB',
      accent: '#16A34A'
    },
    high_contrast: {
      bg: '#000000',
      fg: '#FFE600',
      muted: '#D4D4D8',
      border: '#3F3F46',
      accent: '#FFE600'
    }
  };

  const state = {
    mode: 'text', // 'text' | 'media' | 'front' | 'back'
    audioMode: 'tts', // 'tts' | 'both' | 'mic'
    text: '',
    isWriting: false,
    theme: 'dark', // 'dark' | 'light' | 'high_contrast'
    fontSize: 'auto', // 'auto' | 's' | 'm' | 'l'
    mirror: false,
    showCursor: true,
    mediaKind: 'none', // 'none' | 'image' | 'video'
    mediaUrl: '',
    mediaFill: false,
    videoPlaying: true,
    videoAudio: true,
    videoLoop: false
  };

  function persistSessionState() {
    try {
      window.sessionStorage.setItem('__ntc_state__', JSON.stringify({
        mode: state.mode,
        audioMode: state.audioMode,
        text: state.text,
        theme: state.theme,
        fontSize: state.fontSize,
        mirror: state.mirror,
        mediaKind: state.mediaKind,
        mediaUrl: state.mediaUrl,
        mediaFill: state.mediaFill,
        videoAudio: state.videoAudio,
        videoLoop: state.videoLoop
      }));
    } catch (_) {}
  }

  try {
    let parsed = null;
    try {
      const saved = window.sessionStorage.getItem('__ntc_state__');
      if (saved) parsed = JSON.parse(saved);
    } catch (_) {}
    if (!parsed && window.__NTC_INIT__ && typeof window.__NTC_INIT__ === 'object') {
      parsed = window.__NTC_INIT__;
    }
    if (parsed) {
      if (parsed.mode === 'text' || parsed.mode === 'media' || parsed.mode === 'front' || parsed.mode === 'back') {
        state.mode = parsed.mode;
      }
      if (parsed.audioMode === 'tts' || parsed.audioMode === 'both' || parsed.audioMode === 'mic') {
        state.audioMode = parsed.audioMode;
      }
      if (typeof parsed.text === 'string') state.text = parsed.text;
      if (parsed.theme && THEMES[parsed.theme]) state.theme = parsed.theme;
      if (parsed.fontSize) state.fontSize = parsed.fontSize;
      if (typeof parsed.mirror === 'boolean') state.mirror = parsed.mirror;
      if (parsed.mediaKind === 'image' || parsed.mediaKind === 'video') state.mediaKind = parsed.mediaKind;
      if (typeof parsed.mediaUrl === 'string') state.mediaUrl = parsed.mediaUrl;
      if (typeof parsed.mediaFill === 'boolean') state.mediaFill = parsed.mediaFill;
      if (typeof parsed.videoAudio === 'boolean') state.videoAudio = parsed.videoAudio;
      if (typeof parsed.videoLoop === 'boolean') state.videoLoop = parsed.videoLoop;
    }
  } catch (e) {
    console.warn('[NTC] Failed to read initial state:', e);
  }

  // ---------------- VIDEO COMPOSITOR STATE ----------------
  let compositorCanvas = null;
  let compositorCtx = null;
  let hiddenVideo = null;
  let mediaImage = null;
  let mediaImageLoaded = false;
  let mediaVideo = null;
  let mediaVideoAudioSource = null;
  let activeMediaBlobUrl = null;
  let mediaLoadSeq = 0;
  let renderTimer = null;
  let frameTick = 0;

  const activeProxyVideoTracks = new Set();
  let realCamStream = null;
  let realCamFacing = null;
  let realDeviceId = '';
  let camOpSeq = 0;

  // ---------------- AUDIO MIXER (SILENT TTS + SYNCED VIDEO AUDIO + REAL MIC) ----------------
  let audioCtx = null;
  let audioDest = null;
  let realMicGain = null;
  let ttsGain = null;
  let videoAudioGain = null;
  let keepAliveOsc = null;
  let keepAliveGain = null;
  let realMicStream = null;
  let realMicSource = null;
  let realMicDeviceId = '';
  let micOpSeq = 0;
  let activeTtsNode = null;
  let isTtsSpeaking = false;

  // Decoded PCM buffer for video's audio track (injected on exact same WebRTC channel as TTS!)
  let videoAudioBuffer = null;
  let activeVideoAudioNode = null;
  const activeProxyAudioTracks = new Set();

  function postToNative(payload) {
    try {
      if (window.NuanceTextCamBridge && typeof window.NuanceTextCamBridge.postMessage === 'function') {
        window.NuanceTextCamBridge.postMessage(JSON.stringify(payload));
      }
    } catch (_) {}
  }

  function notifyStreamState(txInfo) {
    postToNative({
      type: 'streamState',
      live: activeProxyVideoTracks.size > 0 || activeProxyAudioTracks.size > 0,
      mode: state.mode,
      audioMode: state.audioMode,
      txInfo: txInfo || ''
    });
  }

  function notifyTtsState(speaking) {
    isTtsSpeaking = Boolean(speaking);
    updateVideoAudioGain();
    postToNative({ type: 'ttsState', speaking: isTtsSpeaking });
  }

  function notifyModeFromWeb(newMode) {
    persistSessionState();
    postToNative({ type: 'modeChangedFromWeb', mode: newMode });
  }

  function notifyError(msg) {
    postToNative({ type: 'error', message: String(msg || 'Unknown media error') });
  }

  function attachHiddenNode(el) {
    if (!el || el.parentNode) return;
    const mount = document.body || document.documentElement;
    if (mount) {
      try {
        mount.appendChild(el);
      } catch (_) {}
    }
  }

  // ===================== VIDEO AUDIO SYNC (EXACT SAME CHANNEL AS TTS) =====================

  let isDecodingVideoAudio = false;
  let isDirectVideoStream = false;
  let videoAudioStartCtxTime = 0;
  let videoAudioStartOffset = 0;
  let isVideoAudioActive = false;

  function notifyVideoAudioState(active, videoStillPlaying) {
    isVideoAudioActive = Boolean(active);
    postToNative({
      type: 'videoAudioState',
      active: isVideoAudioActive,
      playing: typeof videoStillPlaying === 'boolean' ? videoStillPlaying : state.videoPlaying
    });
  }

  function updateVideoAudioGain() {
    if (!videoAudioGain) return;
    const shouldHear =
      state.mode === 'media' &&
      state.mediaKind === 'video' &&
      state.videoAudio &&
      state.videoPlaying;
    // Duck video audio smoothly while TTS speaks so both remain clear
    videoAudioGain.gain.value = shouldHear ? (isTtsSpeaking ? 0.12 : 1.0) : 0.0;
  }

  function stopSyncedVideoAudio() {
    if (activeVideoAudioNode) {
      try {
        activeVideoAudioNode.onended = null;
        activeVideoAudioNode.stop();
        activeVideoAudioNode.disconnect();
      } catch (_) {}
      activeVideoAudioNode = null;
    }
    if (isVideoAudioActive) {
      notifyVideoAudioState(false);
    }
  }

  function normalizeToMonoAudioBuffer(decoded) {
    const len = decoded.length;
    const sr = decoded.sampleRate;
    const numCh = decoded.numberOfChannels;
    const mono = new Float32Array(len);

    if (numCh === 1) {
      mono.set(decoded.getChannelData(0));
    } else {
      const ch0 = decoded.getChannelData(0);
      const ch1 = decoded.getChannelData(1);
      // Detect anti-phase stereo so L+R never cancels out to silence!
      let sumSqL = 0, sumSqMix = 0;
      const step = Math.max(1, Math.floor(len / 8000));
      for (let i = 0; i < len; i += step) {
        const l = ch0[i];
        const m = 0.5 * (l + ch1[i]);
        sumSqL += l * l;
        sumSqMix += m * m;
      }
      const antiPhase = sumSqL > 1e-6 && sumSqMix < sumSqL * 0.35;
      if (antiPhase) {
        mono.set(ch0);
      } else {
        for (let i = 0; i < len; i++) {
          mono[i] = 0.5 * (ch0[i] + ch1[i]);
        }
      }
    }

    let peak = 0;
    let activeSumSq = 0;
    let activeCount = 0;
    for (let i = 0; i < len; i++) {
      const a = Math.abs(mono[i]);
      if (a > peak) peak = a;
      if (a > 0.005) {
        activeSumSq += a * a;
        activeCount++;
      }
    }

    // Normalize video speech loudness to match TTS (~0.20 active RMS) with smooth soft limiter
    const activeRms = activeCount > 0 ? Math.sqrt(activeSumSq / activeCount) : 0;
    let boost = 1.0;
    if (activeRms > 0.001 && activeRms < 0.20) {
      boost = Math.min(6.0, 0.20 / activeRms);
    } else if (peak > 0.002 && peak < 0.85) {
      boost = Math.min(4.5, 0.90 / peak);
    }

    if (boost > 1.02 || peak > 0.98) {
      for (let i = 0; i < len; i++) {
        let v = mono[i] * boost;
        const absV = Math.abs(v);
        if (absV > 0.80) {
          const sign = v < 0 ? -1 : 1;
          v = sign * (0.80 + 0.18 * Math.tanh((absV - 0.80) / 0.18));
        }
        mono[i] = v;
      }
    }

    const outBuf = audioCtx.createBuffer(1, len, sr);
    outBuf.copyToChannel(mono, 0);
    console.log(
      '[NTC-VID-AUD] Normalized mono PCM: dur=' + outBuf.duration.toFixed(2) +
      's srcCh=' + numCh + ' rms=' + activeRms.toFixed(3) + ' peak=' + peak.toFixed(3) +
      ' boost=' + boost.toFixed(2) + 'x'
    );
    return outBuf;
  }

  function startSyncedVideoAudio(forceRestart) {
    if (
      state.mode !== 'media' ||
      state.mediaKind !== 'video' ||
      !state.videoAudio ||
      !state.videoPlaying ||
      !videoAudioBuffer ||
      !mediaVideo ||
      mediaVideo.paused
    ) {
      stopSyncedVideoAudio();
      updateVideoAudioGain();
      return;
    }

    ensureAudioMixer();
    if (!audioCtx || !videoAudioGain) return;

    const dur = videoAudioBuffer.duration || 0;
    const targetOffset = dur > 0.05 ? Math.min(mediaVideo.currentTime || 0, Math.max(0, dur - 0.02)) : 0;

    // Avoid rapid duplicate restarts when playing/seeked/decode fire back-to-back
    if (!forceRestart && activeVideoAudioNode && audioCtx.state === 'running') {
      activeVideoAudioNode.loop = Boolean(state.videoLoop);
      const elapsed = audioCtx.currentTime - videoAudioStartCtxTime;
      const expectedPos = state.videoLoop && dur > 0
        ? ((videoAudioStartOffset + elapsed) % dur)
        : (videoAudioStartOffset + elapsed);
      if (Math.abs(expectedPos - targetOffset) < 0.30) {
        updateVideoAudioGain();
        return;
      }
    }

    const launch = function () {
      stopSyncedVideoAudio();
      if (
        state.mode !== 'media' ||
        state.mediaKind !== 'video' ||
        !state.videoAudio ||
        !state.videoPlaying ||
        !videoAudioBuffer ||
        !mediaVideo ||
        mediaVideo.paused
      ) {
        return;
      }
      try {
        const src = audioCtx.createBufferSource();
        src.buffer = videoAudioBuffer;
        src.loop = Boolean(state.videoLoop);
        // Flows through videoAudioGain -> ttsGain -> audioDest (exact same WebRTC audio channel as TTS!)
        src.connect(videoAudioGain);
        updateVideoAudioGain();

        const curOffset = dur > 0.05 ? Math.min(mediaVideo.currentTime || 0, Math.max(0, dur - 0.02)) : 0;
        src.onended = function () {
          if (activeVideoAudioNode === src) {
            activeVideoAudioNode = null;
            notifyVideoAudioState(false);
          }
          try { src.disconnect(); } catch (_) {}
        };

        src.start(0, curOffset);
        activeVideoAudioNode = src;
        videoAudioStartCtxTime = audioCtx.currentTime;
        videoAudioStartOffset = curOffset;
        notifyVideoAudioState(true, true);
        console.log(
          '[NTC-VID-AUD] Injecting mono video audio into TTS channel: dur=' +
          dur.toFixed(2) + 's offset=' + curOffset.toFixed(2) + 's loop=' + state.videoLoop +
          ' gain=' + videoAudioGain.gain.value + ' ctx=' + audioCtx.state
        );
      } catch (e) {
        console.warn('[NTC-VID-AUD] Failed starting synced video audio:', e);
      }
    };

    if (audioCtx.state === 'suspended') {
      audioCtx.resume().then(launch).catch(function () {});
    } else {
      launch();
    }
  }

  // Fallback ONLY for >80MB direct streams or if decodeAudioData fails (NEVER alongside videoAudioBuffer!)
  function connectMediaVideoElementFallback() {
    if (videoAudioBuffer || isDecodingVideoAudio || !mediaVideo || !audioCtx || !videoAudioGain) return;
    if (!mediaVideoAudioSource) {
      try {
        mediaVideoAudioSource = audioCtx.createMediaElementSource(mediaVideo);
        mediaVideoAudioSource.connect(videoAudioGain);
        mediaVideo.muted = false;
      } catch (e) {
        console.warn('[NTC-VID-AUD] Element fallback connect warning:', e);
      }
    }
    updateVideoAudioGain();
  }

  // ===================== VIDEO COMPOSITOR =====================

  function revokeActiveMediaBlob() {
    if (activeMediaBlobUrl) {
      try { URL.revokeObjectURL(activeMediaBlobUrl); } catch (_) {}
      activeMediaBlobUrl = null;
    }
  }

  function ensureMediaVideo() {
    if (!mediaVideo) {
      mediaVideo = document.createElement('video');
      mediaVideo.playsInline = true;
      mediaVideo.loop = Boolean(state.videoLoop);
      mediaVideo.preload = 'auto';
      mediaVideo.muted = true; // Keep <video> muted so audio ONLY goes through Web Audio -> WebRTC!
      mediaVideo.poster = 'data:image/gif;base64,R0lGODlhAQABAIAAAAAAAP///yH5BAEAAAAALAAAAAABAAEAAAIBRAA7';
      mediaVideo.setAttribute('playsinline', '');
      mediaVideo.style.cssText =
        'position:fixed;bottom:0;left:4px;width:2px;height:2px;opacity:0.01;pointer-events:none;z-index:-9999;';
      mediaVideo.addEventListener('loadedmetadata', function () {
        console.log(
          '[NTC-MEDIA] Video ready: ' + mediaVideo.videoWidth + 'x' + mediaVideo.videoHeight +
          ' dur=' + (mediaVideo.duration || 0).toFixed(1) + 's'
        );
        syncMediaPlayback();
        renderFrame();
      });
      mediaVideo.addEventListener('playing', function () {
        console.log('[NTC-MEDIA] Video playing');
        if (videoAudioBuffer) {
          startSyncedVideoAudio(false);
        }
      });
      mediaVideo.addEventListener('seeked', function () {
        if (videoAudioBuffer && mediaVideo && !mediaVideo.paused) {
          startSyncedVideoAudio(false);
        }
      });
      mediaVideo.addEventListener('pause', function () {
        stopSyncedVideoAudio();
      });
      mediaVideo.addEventListener('ended', function () {
        stopSyncedVideoAudio();
        if (!state.videoLoop) {
          state.videoPlaying = false;
          notifyVideoAudioState(false, false);
          console.log('[NTC-MEDIA] Video finished (clean silence for AI response)');
        }
      });
      mediaVideo.addEventListener('error', function () {
        const code = mediaVideo.error ? mediaVideo.error.code : 'unknown';
        const msg = mediaVideo.error && mediaVideo.error.message ? mediaVideo.error.message : '';
        console.error('[NTC-MEDIA] Video element error code=' + code + ' msg=' + msg);
        notifyError('Video decode error (code=' + code + (msg ? ': ' + msg : '') + ')');
      });
    }
    mediaVideo.loop = Boolean(state.videoLoop);
    attachHiddenNode(mediaVideo);
  }

  function syncMediaPlayback() {
    updateVideoAudioGain();
    if (activeVideoAudioNode) {
      activeVideoAudioNode.loop = Boolean(state.videoLoop);
    }
    if (!mediaVideo) return;
    mediaVideo.loop = Boolean(state.videoLoop);

    if (state.mode === 'media' && state.mediaKind === 'video' && mediaVideo.src) {
      if (state.videoPlaying) {
        if (isDirectVideoStream && !videoAudioBuffer && !isDecodingVideoAudio && state.videoAudio) {
          ensureAudioMixer();
          connectMediaVideoElementFallback();
        }
        // If ended and user taps Play again, rewind cleanly to 0
        if (mediaVideo.ended) {
          try { mediaVideo.currentTime = 0; } catch (_) {}
        }
        mediaVideo.play().then(function () {
          if (videoAudioBuffer) {
            startSyncedVideoAudio(false);
          }
        }).catch(function (e) {
          console.warn('[NTC-MEDIA] video.play() warning:', e && e.message ? e.message : e);
        });
      } else {
        stopSyncedVideoAudio();
        try { mediaVideo.pause(); } catch (_) {}
      }
    } else {
      stopSyncedVideoAudio();
      try { mediaVideo.pause(); } catch (_) {}
    }
  }

  function loadMediaIntoElements(url, kind, sizeBytes) {
    const seq = ++mediaLoadSeq;
    state.mediaUrl = url || '';
    state.mediaKind = kind === 'image' || kind === 'video' ? kind : 'none';
    persistSessionState();

    stopSyncedVideoAudio();
    videoAudioBuffer = null;
    isDecodingVideoAudio = false;
    isDirectVideoStream = false;

    if (state.mediaKind === 'image' && state.mediaUrl) {
      if (mediaVideo) {
        try { mediaVideo.pause(); } catch (_) {}
      }
      revokeActiveMediaBlob();
      mediaImageLoaded = false;
      const img = new Image();
      img.onload = function () {
        if (seq !== mediaLoadSeq) return;
        mediaImage = img;
        mediaImageLoaded = true;
        console.log('[NTC-MEDIA] Photo loaded: ' + img.naturalWidth + 'x' + img.naturalHeight);
        renderFrame();
      };
      img.onerror = function () {
        if (seq !== mediaLoadSeq) return;
        mediaImageLoaded = false;
        console.error('[NTC-MEDIA] Failed to load photo');
        notifyError('Failed to load selected photo');
      };
      img.src = state.mediaUrl;
    } else if (state.mediaKind === 'video' && state.mediaUrl) {
      ensureMediaVideo();
      state.videoPlaying = true;
      const maxBlobBytes = 80 * 1024 * 1024;
      const useBlob = !sizeBytes || sizeBytes <= maxBlobBytes;

      if (useBlob) {
        isDecodingVideoAudio = true;
        console.log('[NTC-MEDIA] Fetching video into Blob + decoding mono PCM audio (' + (sizeBytes || '?') + 'B)');
        fetch(state.mediaUrl)
          .then(function (resp) {
            if (!resp.ok) throw new Error('HTTP ' + resp.status);
            return resp.blob();
          })
          .then(function (blob) {
            if (seq !== mediaLoadSeq) return;
            revokeActiveMediaBlob();
            activeMediaBlobUrl = URL.createObjectURL(blob);
            console.log('[NTC-MEDIA] Video Blob ready: size=' + blob.size + ' type=' + blob.type);
            mediaVideo.muted = true;
            mediaVideo.src = activeMediaBlobUrl;
            mediaVideo.load();
            syncMediaPlayback();

            // Decode video's audio track directly into a loudness-normalized mono PCM buffer for the TTS channel!
            blob.arrayBuffer().then(function (arrBuf) {
              if (seq !== mediaLoadSeq) return;
              ensureAudioMixer();
              if (!audioCtx) {
                isDecodingVideoAudio = false;
                return;
              }
              audioCtx.decodeAudioData(arrBuf.slice(0))
                .then(function (decoded) {
                  if (seq !== mediaLoadSeq) return;
                  isDecodingVideoAudio = false;
                  videoAudioBuffer = normalizeToMonoAudioBuffer(decoded);
                  if (mediaVideo && !mediaVideo.paused && state.mode === 'media' && state.videoAudio) {
                    if (mediaVideo.currentTime > 0.08 && mediaVideo.currentTime < 1.5) {
                      try { mediaVideo.currentTime = 0; } catch (_) {}
                    }
                    startSyncedVideoAudio(true);
                  }
                })
                .catch(function (decErr) {
                  if (seq !== mediaLoadSeq) return;
                  isDecodingVideoAudio = false;
                  isDirectVideoStream = true;
                  console.warn('[NTC-VID-AUD] Decode fallback:', decErr && decErr.message ? decErr.message : decErr);
                  if (state.videoAudio) {
                    connectMediaVideoElementFallback();
                  }
                });
            }).catch(function () {
              if (seq === mediaLoadSeq) isDecodingVideoAudio = false;
            });
          })
          .catch(function (err) {
            if (seq !== mediaLoadSeq) return;
            isDecodingVideoAudio = false;
            isDirectVideoStream = true;
            console.warn('[NTC-MEDIA] Blob fetch failed, falling back to direct URL:', err);
            mediaVideo.src = state.mediaUrl;
            mediaVideo.load();
            syncMediaPlayback();
          });
      } else {
        isDirectVideoStream = true;
        revokeActiveMediaBlob();
        console.log('[NTC-MEDIA] Streaming large video directly from ' + state.mediaUrl);
        mediaVideo.src = state.mediaUrl;
        mediaVideo.load();
        syncMediaPlayback();
      }
    } else {
      mediaImageLoaded = false;
      revokeActiveMediaBlob();
      if (mediaVideo) {
        try {
          mediaVideo.pause();
          mediaVideo.removeAttribute('src');
          mediaVideo.load();
        } catch (_) {}
      }
    }
  }

  function ensureCompositor() {
    if (!compositorCanvas) {
      compositorCanvas = document.createElement('canvas');
      compositorCanvas.width = CANVAS_W;
      compositorCanvas.height = CANVAS_H;
      compositorCanvas.style.cssText =
        'position:fixed;bottom:0;right:0;width:2px;height:2px;opacity:0.01;pointer-events:none;z-index:-9999;';
      compositorCtx = compositorCanvas.getContext('2d', {
        alpha: false,
        willReadFrequently: true
      });
    }
    if (!hiddenVideo) {
      hiddenVideo = document.createElement('video');
      hiddenVideo.muted = true;
      hiddenVideo.playsInline = true;
      hiddenVideo.autoplay = true;
      hiddenVideo.setAttribute('playsinline', '');
      hiddenVideo.setAttribute('muted', '');
      hiddenVideo.setAttribute('autoplay', '');
      hiddenVideo.style.cssText =
        'position:fixed;bottom:0;left:0;width:2px;height:2px;opacity:0.01;pointer-events:none;z-index:-9999;';
    }
    attachHiddenNode(compositorCanvas);
    attachHiddenNode(hiddenVideo);
    if (mediaLoadSeq === 0 && state.mediaKind === 'video' && state.mediaUrl) {
      loadMediaIntoElements(state.mediaUrl, 'video');
    } else if (mediaLoadSeq === 0 && state.mediaKind === 'image' && state.mediaUrl && !mediaImage) {
      loadMediaIntoElements(state.mediaUrl, 'image');
    }
  }

  function wrapLines(ctx, text, maxWidth) {
    const paragraphs = text.split(/\r?\n/);
    const lines = [];
    for (let p = 0; p < paragraphs.length; p++) {
      const para = paragraphs[p].trim();
      if (!para) {
        lines.push('');
        continue;
      }
      const words = para.split(/\s+/);
      let current = '';
      for (let w = 0; w < words.length; w++) {
        const word = words[w];
        const candidate = current ? current + ' ' + word : word;
        if (ctx.measureText(candidate).width <= maxWidth) {
          current = candidate;
        } else {
          if (current) {
            lines.push(current);
            current = '';
          }
          if (ctx.measureText(word).width > maxWidth) {
            let chunk = '';
            for (let c = 0; c < word.length; c++) {
              const nextChunk = chunk + word[c];
              if (ctx.measureText(nextChunk).width > maxWidth && chunk) {
                lines.push(chunk);
                chunk = word[c];
              } else {
                chunk = nextChunk;
              }
            }
            current = chunk;
          } else {
            current = word;
          }
        }
      }
      if (current) lines.push(current);
    }
    return lines;
  }

  function computeLayout(ctx, text, maxWidth, maxHeight) {
    const presetMax =
      state.fontSize === 's' ? 46 :
      state.fontSize === 'm' ? 66 :
      state.fontSize === 'l' ? 86 : 96;
    const minPx = 32;

    for (let px = presetMax; px >= minPx; px -= 4) {
      ctx.font = '800 ' + px + 'px -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif';
      const lines = wrapLines(ctx, text, maxWidth);
      const lineHeight = Math.round(px * 1.24);
      const totalH = lines.length * lineHeight;
      if (totalH <= maxHeight) {
        return { px: px, lines: lines, lineHeight: lineHeight, totalH: totalH };
      }
    }

    ctx.font = '800 ' + minPx + 'px -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif';
    const fallbackLines = wrapLines(ctx, text, maxWidth);
    const lineHeight = Math.round(minPx * 1.22);
    const maxVisible = Math.max(1, Math.floor(maxHeight / lineHeight));
    const clipped = fallbackLines.slice(0, maxVisible);
    return { px: minPx, lines: clipped, lineHeight: lineHeight, totalH: clipped.length * lineHeight };
  }

  function drawTextFrame(ctx) {
    const theme = THEMES[state.theme] || THEMES.dark;
    ctx.save();

    ctx.fillStyle = theme.bg;
    ctx.fillRect(0, 0, CANVAS_W, CANVAS_H);

    if (state.mirror) {
      ctx.translate(CANVAS_W, 0);
      ctx.scale(-1, 1);
    }

    const padX = 156;
    const padY = 96;
    const usableW = CANVAS_W - padX * 2;
    const usableH = CANVAS_H - padY * 2;

    const borderColor = isTtsSpeaking ? '#38BDF8' : (state.isWriting ? '#F59E0B' : theme.border);
    ctx.strokeStyle = borderColor;
    ctx.lineWidth = (isTtsSpeaking || state.isWriting) ? 6 : 4;
    ctx.strokeRect(132, 36, CANVAS_W - 264, CANVAS_H - 72);

    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    const centerY = Math.round(CANVAS_H * 0.47);

    if (state.isWriting) {
      // Animated "Writing... Please wait" card while user composes a message
      const dotCount = (Math.floor(frameTick / 12) % 3) + 1;
      const dots = '.'.repeat(dotCount);
      ctx.fillStyle = theme.fg;
      ctx.font = '800 72px -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif';
      ctx.fillText('Writing' + dots, CANVAS_W / 2, centerY - 36);

      ctx.fillStyle = '#F59E0B';
      ctx.font = '700 44px -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif';
      ctx.fillText('Please wait', CANVAS_W / 2, centerY + 46);
    } else {
      const trimmed = (state.text || '').trim();
      if (!trimmed) {
        ctx.fillStyle = theme.muted;
        ctx.font = '800 58px -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif';
        ctx.fillText('Listening...', CANVAS_W / 2, centerY - 22);

        ctx.font = '600 28px -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif';
        ctx.fillText('TextCam Active', CANVAS_W / 2, centerY + 46);
      } else {
        const layout = computeLayout(ctx, trimmed, usableW, usableH);
        ctx.fillStyle = theme.fg;
        ctx.font = '800 ' + layout.px + 'px -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif';

        const startY = centerY - layout.totalH / 2 + layout.lineHeight / 2;
        for (let i = 0; i < layout.lines.length; i++) {
          ctx.fillText(layout.lines[i], CANVAS_W / 2, startY + i * layout.lineHeight);
        }

        if (state.showCursor && Math.floor(frameTick / 15) % 2 === 0) {
          const cursorY = Math.min(CANVAS_H - 90, startY + layout.lines.length * layout.lineHeight + 8);
          ctx.fillStyle = isTtsSpeaking ? '#38BDF8' : theme.accent;
          ctx.fillRect(CANVAS_W / 2 - 28, cursorY, 56, 6);
        }
      }
    }

    const pulse = (Math.sin(frameTick * (isTtsSpeaking || state.isWriting ? 0.32 : 0.14)) + 1) * 0.5;
    const dotRadius = 6 + pulse * (isTtsSpeaking || state.isWriting ? 5 : 3);
    ctx.fillStyle = isTtsSpeaking ? '#38BDF8' : (state.isWriting ? '#F59E0B' : theme.accent);
    ctx.beginPath();
    ctx.arc(CANVAS_W / 2, CANVAS_H - 56, dotRadius, 0, Math.PI * 2);
    ctx.fill();

    ctx.restore();
  }

  function drawMediaSource(ctx, sourceEl, srcW, srcH) {
    ctx.save();
    ctx.fillStyle = '#0B0F17';
    ctx.fillRect(0, 0, CANVAS_W, CANVAS_H);

    if (state.mirror) {
      ctx.translate(CANVAS_W, 0);
      ctx.scale(-1, 1);
    }

    const srcRatio = srcW / srcH;
    const dstRatio = CANVAS_W / CANVAS_H;

    if (state.mediaFill) {
      let sx = 0, sy = 0, sw = srcW, sh = srcH;
      if (srcRatio > dstRatio) {
        sw = srcH * dstRatio;
        sx = (srcW - sw) / 2;
      } else {
        sh = srcW / dstRatio;
        sy = (srcH - sh) / 2;
      }
      ctx.drawImage(sourceEl, sx, sy, sw, sh, 0, 0, CANVAS_W, CANVAS_H);
    } else {
      let dw = CANVAS_W, dh = CANVAS_H, dx = 0, dy = 0;
      if (srcRatio > dstRatio) {
        dh = CANVAS_W / srcRatio;
        dy = (CANVAS_H - dh) / 2;
      } else {
        dw = CANVAS_H * srcRatio;
        dx = (CANVAS_W - dw) / 2;
      }
      ctx.drawImage(sourceEl, 0, 0, srcW, srcH, dx, dy, dw, dh);
    }

    // Optional compact "Writing... Please wait" pill overlay while typing over media
    if (state.isWriting) {
      const dotCount = (Math.floor(frameTick / 12) % 3) + 1;
      const label = 'Writing' + '.'.repeat(dotCount) + ' Please wait';
      ctx.fillStyle = 'rgba(11, 15, 23, 0.78)';
      ctx.fillRect(190, CANVAS_H - 108, CANVAS_W - 380, 68);
      ctx.strokeStyle = '#F59E0B';
      ctx.lineWidth = 3;
      ctx.strokeRect(190, CANVAS_H - 108, CANVAS_W - 380, 68);
      ctx.fillStyle = '#FFFFFF';
      ctx.textAlign = 'center';
      ctx.textBaseline = 'middle';
      ctx.font = '800 32px -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif';
      ctx.fillText(label, CANVAS_W / 2, CANVAS_H - 74);
    }

    ctx.fillStyle = (frameTick & 1) === 0 ? 'rgba(255,255,255,0.04)' : 'rgba(255,255,255,0.08)';
    ctx.fillRect(4, 4, 2, 2);

    ctx.restore();
  }

  function drawMediaFrame(ctx) {
    if (state.mediaKind === 'image' && mediaImage && mediaImageLoaded && mediaImage.naturalWidth > 0) {
      drawMediaSource(ctx, mediaImage, mediaImage.naturalWidth, mediaImage.naturalHeight);
      return;
    }

    if (state.mediaKind === 'video' && mediaVideo) {
      attachHiddenNode(mediaVideo);
      if (mediaVideo.readyState >= 2 && mediaVideo.videoWidth > 0 && mediaVideo.videoHeight > 0) {
        drawMediaSource(ctx, mediaVideo, mediaVideo.videoWidth, mediaVideo.videoHeight);
        return;
      }
    }

    ctx.fillStyle = '#0B0F17';
    ctx.fillRect(0, 0, CANVAS_W, CANVAS_H);
    ctx.fillStyle = '#C084FC';
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.font = '800 44px -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif';
    ctx.fillText(
      state.mediaKind === 'none' ? 'Pick a Photo or Video' : 'Loading Media...',
      CANVAS_W / 2,
      CANVAS_H / 2
    );
    const pulse = (Math.sin(frameTick * 0.18) + 1) * 0.5;
    ctx.beginPath();
    ctx.arc(CANVAS_W / 2, CANVAS_H - 56, 6 + pulse * 3, 0, Math.PI * 2);
    ctx.fill();
  }

  function drawCameraFrame(ctx) {
    attachHiddenNode(hiddenVideo);
    const ready = hiddenVideo && hiddenVideo.readyState >= 2 && hiddenVideo.videoWidth > 0 && hiddenVideo.videoHeight > 0;

    if (!ready) {
      ctx.fillStyle = '#0B0F17';
      ctx.fillRect(0, 0, CANVAS_W, CANVAS_H);
      ctx.fillStyle = '#94A3B8';
      ctx.textAlign = 'center';
      ctx.textBaseline = 'middle';
      ctx.font = '700 36px -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif';
      ctx.fillText(state.mode === 'back' ? 'Opening Back Camera...' : 'Opening Front Camera...', CANVAS_W / 2, CANVAS_H / 2);
      const pulse = (Math.sin(frameTick * 0.2) + 1) * 0.5;
      ctx.fillStyle = '#3B82F6';
      ctx.beginPath();
      ctx.arc(CANVAS_W / 2, CANVAS_H - 56, 6 + pulse * 3, 0, Math.PI * 2);
      ctx.fill();
      return;
    }

    const vw = hiddenVideo.videoWidth;
    const vh = hiddenVideo.videoHeight;
    const srcRatio = vw / vh;
    const dstRatio = CANVAS_W / CANVAS_H;

    let sx = 0, sy = 0, sw = vw, sh = vh;
    if (srcRatio > dstRatio) {
      sw = vh * dstRatio;
      sx = (vw - sw) / 2;
    } else {
      sh = vw / dstRatio;
      sy = (vh - sh) / 2;
    }

    ctx.save();
    if (state.mirror) {
      ctx.translate(CANVAS_W, 0);
      ctx.scale(-1, 1);
    }
    ctx.drawImage(hiddenVideo, sx, sy, sw, sh, 0, 0, CANVAS_W, CANVAS_H);

    if (state.isWriting) {
      const dotCount = (Math.floor(frameTick / 12) % 3) + 1;
      const label = 'Writing' + '.'.repeat(dotCount) + ' Please wait';
      ctx.fillStyle = 'rgba(11, 15, 23, 0.78)';
      ctx.fillRect(190, CANVAS_H - 108, CANVAS_W - 380, 68);
      ctx.strokeStyle = '#F59E0B';
      ctx.lineWidth = 3;
      ctx.strokeRect(190, CANVAS_H - 108, CANVAS_W - 380, 68);
      ctx.fillStyle = '#FFFFFF';
      ctx.textAlign = 'center';
      ctx.textBaseline = 'middle';
      ctx.font = '800 32px -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif';
      ctx.fillText(label, CANVAS_W / 2, CANVAS_H - 74);
    }

    ctx.restore();
  }

  function pushFramesToTracks() {
    activeProxyVideoTracks.forEach(function (t) {
      try {
        if (t.readyState === 'live' && typeof t.requestFrame === 'function') {
          t.requestFrame();
        }
      } catch (_) {}
    });
  }

  function renderFrame() {
    if (!compositorCtx) return;
    attachHiddenNode(compositorCanvas);
    frameTick = (frameTick + 1) & 0x7fffffff;
    if (state.mode === 'text') {
      drawTextFrame(compositorCtx);
    } else if (state.mode === 'media') {
      drawMediaFrame(compositorCtx);
    } else {
      drawCameraFrame(compositorCtx);
    }
    pushFramesToTracks();
  }

  function startRenderLoop() {
    ensureCompositor();
    renderFrame();
    if (!renderTimer) {
      renderTimer = window.setInterval(renderFrame, FRAME_MS);
    }
  }

  function stopRenderLoop() {
    if (renderTimer) {
      window.clearInterval(renderTimer);
      renderTimer = null;
    }
  }

  function stopRealCameraNow() {
    if (realCamStream) {
      try {
        realCamStream.getTracks().forEach(function (t) {
          try { t.stop(); } catch (_) {}
        });
      } catch (_) {}
      realCamStream = null;
    }
    realCamFacing = null;
    if (hiddenVideo) {
      try { hiddenVideo.srcObject = null; } catch (_) {}
    }
  }

  const mediaDevices = navigator && navigator.mediaDevices;
  const origGetUserMedia =
    mediaDevices && typeof mediaDevices.getUserMedia === 'function'
      ? mediaDevices.getUserMedia.bind(mediaDevices)
      : null;
  const origEnumerateDevices =
    mediaDevices && typeof mediaDevices.enumerateDevices === 'function'
      ? mediaDevices.enumerateDevices.bind(mediaDevices)
      : null;

  async function syncRealCamera() {
    const mySeq = ++camOpSeq;

    if (activeProxyVideoTracks.size <= 0 || state.mode === 'text' || state.mode === 'media' || !origGetUserMedia) {
      stopRealCameraNow();
      return;
    }

    const desiredFacing = state.mode === 'back' ? 'environment' : 'user';
    const alreadyLive =
      realCamStream &&
      realCamFacing === desiredFacing &&
      realCamStream.getVideoTracks().some(function (t) { return t.readyState === 'live'; });

    if (alreadyLive) {
      return;
    }

    const wasSwitchingPhysical = Boolean(realCamStream);
    stopRealCameraNow();

    if (wasSwitchingPhysical) {
      await new Promise(function (r) { setTimeout(r, 140); });
    }

    if (mySeq !== camOpSeq || activeProxyVideoTracks.size <= 0 || state.mode === 'text' || state.mode === 'media') {
      return;
    }

    try {
      const camStream = await origGetUserMedia({
        audio: false,
        video: {
          facingMode: { ideal: desiredFacing },
          width: { ideal: CANVAS_W },
          height: { ideal: CANVAS_H }
        }
      });

      if (mySeq !== camOpSeq || activeProxyVideoTracks.size <= 0 || state.mode === 'text' || state.mode === 'media') {
        camStream.getTracks().forEach(function (t) { try { t.stop(); } catch (_) {} });
        return;
      }

      realCamStream = camStream;
      realCamFacing = desiredFacing;
      const vTrack = camStream.getVideoTracks()[0];
      if (vTrack && typeof vTrack.getSettings === 'function') {
        const s = vTrack.getSettings();
        if (s && s.deviceId) realDeviceId = s.deviceId;
      }

      ensureCompositor();
      hiddenVideo.srcObject = camStream;
      try {
        await hiddenVideo.play();
      } catch (_) {}
    } catch (err) {
      console.error('[NTC] Real camera open error:', err);
      notifyError('Camera error: ' + (err && err.message ? err.message : String(err)));
    }
  }

  function decorateProxyVideoTrack(rawTrack) {
    let isStopped = false;
    const origStop = rawTrack.stop.bind(rawTrack);
    const origClone = rawTrack.clone ? rawTrack.clone.bind(rawTrack) : null;

    activeProxyVideoTracks.add(rawTrack);

    rawTrack.stop = function () {
      if (!isStopped) {
        isStopped = true;
        activeProxyVideoTracks.delete(rawTrack);
        if (activeProxyVideoTracks.size === 0) {
          stopRenderLoop();
          stopRealCameraNow();
          stopSyncedVideoAudio();
          if (mediaVideo) {
            try { mediaVideo.pause(); } catch (_) {}
          }
        }
        notifyStreamState();
      }
      return origStop();
    };

    if (origClone) {
      rawTrack.clone = function () {
        const cloned = origClone();
        decorateProxyVideoTrack(cloned);
        notifyStreamState();
        return cloned;
      };
    }

    rawTrack.getSettings = function () {
      const isVirtual = state.mode === 'text' || state.mode === 'media';
      return {
        width: CANVAS_W,
        height: CANVAS_H,
        frameRate: TARGET_FPS,
        aspectRatio: CANVAS_W / CANVAS_H,
        resizeMode: 'none',
        facingMode: state.mode === 'front' ? 'user' : 'environment',
        deviceId: isVirtual ? VIRTUAL_DEVICE_ID : (realDeviceId || 'real-camera-' + state.mode),
        groupId: isVirtual ? VIRTUAL_GROUP_ID : 'real-camera-group'
      };
    };

    rawTrack.getCapabilities = function () {
      const isVirtual = state.mode === 'text' || state.mode === 'media';
      return {
        width: { min: 160, max: 1280 },
        height: { min: 120, max: 1280 },
        frameRate: { min: 1, max: 30 },
        aspectRatio: { min: 0.5, max: 2.0 },
        facingMode: ['user', 'environment'],
        resizeMode: ['none', 'crop-and-scale'],
        deviceId: isVirtual ? VIRTUAL_DEVICE_ID : (realDeviceId || 'real-camera-' + state.mode)
      };
    };

    rawTrack.applyConstraints = function () {
      return Promise.resolve();
    };

    try {
      Object.defineProperty(rawTrack, 'label', {
        configurable: true,
        get: function () {
          if (state.mode === 'text') return 'Virtual Text Camera';
          if (state.mode === 'media') return 'Virtual Media Camera';
          return state.mode === 'back' ? 'Back Camera' : 'Front Camera';
        }
      });
    } catch (_) {}

    return rawTrack;
  }

  function acquireProxyVideoTrack() {
    startRenderLoop();
    const capturedStream = compositorCanvas.captureStream(TARGET_FPS);
    const rawTrack = capturedStream.getVideoTracks()[0];
    decorateProxyVideoTrack(rawTrack);
    renderFrame();
    syncRealCamera();
    syncMediaPlayback();
    notifyStreamState();
    console.log(
      '[NTC] Acquired proxy video track: mode=' + state.mode +
      ' activeVideoTracks=' + activeProxyVideoTracks.size
    );
    return rawTrack;
  }

  // ===================== VIRTUAL AUDIO MIXER (SILENT TTS + SYNCED VIDEO AUDIO + REAL MIC) =====================

  function ensureAudioMixer() {
    if (audioCtx) return;
    const AudioContextCtor = window.AudioContext || window.webkitAudioContext;
    if (!AudioContextCtor) return;

    try {
      audioCtx = new AudioContextCtor({ sampleRate: 48000 });
    } catch (_) {
      audioCtx = new AudioContextCtor();
    }

    audioDest = audioCtx.createMediaStreamDestination();

    realMicGain = audioCtx.createGain();
    realMicGain.gain.value = state.audioMode === 'tts' ? 0.0 : 1.0;
    realMicGain.connect(audioDest);

    ttsGain = audioCtx.createGain();
    ttsGain.gain.value = 1.0;
    ttsGain.connect(audioDest);

    videoAudioGain = audioCtx.createGain();
    videoAudioGain.gain.value =
      (state.mode === 'media' && state.mediaKind === 'video' && state.videoAudio) ? 1.0 : 0.0;
    videoAudioGain.connect(ttsGain);

    keepAliveOsc = audioCtx.createOscillator();
    keepAliveOsc.frequency.value = 440;
    keepAliveGain = audioCtx.createGain();
    keepAliveGain.gain.value = 0.00001;
    keepAliveOsc.connect(keepAliveGain);
    keepAliveGain.connect(audioDest);
    keepAliveOsc.start();
  }

  function stopRealMicNow() {
    if (realMicSource) {
      try { realMicSource.disconnect(); } catch (_) {}
      realMicSource = null;
    }
    if (realMicStream) {
      try {
        realMicStream.getTracks().forEach(function (t) {
          try { t.stop(); } catch (_) {}
        });
      } catch (_) {}
      realMicStream = null;
    }
  }

  async function syncRealMic() {
    const mySeq = ++micOpSeq;

    if (realMicGain) {
      realMicGain.gain.value = state.audioMode === 'tts' ? 0.0 : 1.0;
    }

    if (activeProxyAudioTracks.size <= 0 || state.audioMode === 'tts' || !origGetUserMedia) {
      stopRealMicNow();
      return;
    }

    const alreadyLive =
      realMicStream &&
      realMicStream.getAudioTracks().some(function (t) { return t.readyState === 'live'; });

    if (alreadyLive) {
      return;
    }

    stopRealMicNow();

    try {
      const micStream = await origGetUserMedia({
        video: false,
        audio: {
          echoCancellation: true,
          noiseSuppression: true,
          autoGainControl: true
        }
      });

      if (mySeq !== micOpSeq || activeProxyAudioTracks.size <= 0 || state.audioMode === 'tts') {
        micStream.getTracks().forEach(function (t) { try { t.stop(); } catch (_) {} });
        return;
      }

      realMicStream = micStream;
      const aTrack = micStream.getAudioTracks()[0];
      if (aTrack && typeof aTrack.getSettings === 'function') {
        const s = aTrack.getSettings();
        if (s && s.deviceId) realMicDeviceId = s.deviceId;
      }

      ensureAudioMixer();
      if (audioCtx.state === 'suspended') {
        try { await audioCtx.resume(); } catch (_) {}
      }
      realMicSource = audioCtx.createMediaStreamSource(micStream);
      realMicSource.connect(realMicGain);
      console.log('[NTC-AUDIO] Real mic connected to WebRTC mixer (audioMode=' + state.audioMode + ')');
    } catch (err) {
      console.error('[NTC-AUDIO] Real mic open error:', err);
      notifyError('Mic error: ' + (err && err.message ? err.message : String(err)));
    }
  }

  function decorateProxyAudioTrack(rawTrack) {
    let isStopped = false;
    const origStop = rawTrack.stop.bind(rawTrack);
    const origClone = rawTrack.clone ? rawTrack.clone.bind(rawTrack) : null;

    activeProxyAudioTracks.add(rawTrack);

    rawTrack.stop = function () {
      if (!isStopped) {
        isStopped = true;
        activeProxyAudioTracks.delete(rawTrack);
        if (activeProxyAudioTracks.size === 0) {
          stopRealMicNow();
          stopSyncedVideoAudio();
        }
        notifyStreamState();
      }
      return origStop();
    };

    if (origClone) {
      rawTrack.clone = function () {
        const cloned = origClone();
        decorateProxyAudioTrack(cloned);
        notifyStreamState();
        return cloned;
      };
    }

    rawTrack.getSettings = function () {
      return {
        channelCount: 1,
        sampleRate: audioCtx ? audioCtx.sampleRate : 48000,
        echoCancellation: true,
        noiseSuppression: true,
        autoGainControl: true,
        deviceId: state.audioMode === 'tts' ? VIRTUAL_MIC_ID : (realMicDeviceId || 'default'),
        groupId: state.audioMode === 'tts' ? VIRTUAL_MIC_GROUP : 'default'
      };
    };

    rawTrack.getCapabilities = function () {
      return {
        channelCount: { min: 1, max: 2 },
        sampleRate: { min: 16000, max: 48000 },
        echoCancellation: [true, false],
        noiseSuppression: [true, false],
        autoGainControl: [true, false],
        deviceId: state.audioMode === 'tts' ? VIRTUAL_MIC_ID : (realMicDeviceId || 'default')
      };
    };

    rawTrack.applyConstraints = function () {
      return Promise.resolve();
    };

    try {
      Object.defineProperty(rawTrack, 'label', {
        configurable: true,
        get: function () {
          if (state.audioMode === 'tts') return 'Virtual Silent TTS Mic';
          return state.audioMode === 'both' ? 'Mic + Virtual TTS' : 'Microphone';
        }
      });
    } catch (_) {}

    return rawTrack;
  }

  async function acquireProxyAudioTrack() {
    ensureAudioMixer();
    if (audioCtx && audioCtx.state === 'suspended') {
      try { await audioCtx.resume(); } catch (_) {}
    }
    const destTrack = audioDest.stream.getAudioTracks()[0];
    const proxyTrack = typeof destTrack.clone === 'function' ? destTrack.clone() : destTrack;
    decorateProxyAudioTrack(proxyTrack);
    syncRealMic();
    syncMediaPlayback();
    notifyStreamState();
    console.log(
      '[NTC-AUDIO] Acquired proxy audio track: audioMode=' + state.audioMode +
      ' activeAudioTracks=' + activeProxyAudioTracks.size
    );
    return proxyTrack;
  }

  async function playTtsBase64(b64, utteranceId) {
    try {
      ensureAudioMixer();
      if (!audioCtx || !audioDest) {
        notifyError('AudioContext unavailable for TTS');
        return;
      }
      if (audioCtx.state === 'suspended') {
        await audioCtx.resume();
      }

      const binaryStr = window.atob(b64);
      const len = binaryStr.length;
      const bytes = new Uint8Array(len);
      for (let i = 0; i < len; i++) {
        bytes[i] = binaryStr.charCodeAt(i);
      }

      const decodedBuffer = await audioCtx.decodeAudioData(bytes.buffer.slice(0));

      if (activeTtsNode) {
        try {
          activeTtsNode.onended = null;
          activeTtsNode.stop();
          activeTtsNode.disconnect();
        } catch (_) {}
        activeTtsNode = null;
      }

      const srcNode = audioCtx.createBufferSource();
      srcNode.buffer = decodedBuffer;
      srcNode.connect(ttsGain);

      activeTtsNode = srcNode;
      notifyTtsState(true);
      renderFrame();

      srcNode.onended = function () {
        if (activeTtsNode === srcNode) {
          activeTtsNode = null;
          notifyTtsState(false);
          renderFrame();
        }
        try { srcNode.disconnect(); } catch (_) {}
      };

      srcNode.start(0);
      console.log(
        '[NTC-TTS] Injecting silent voice: id=' + utteranceId +
        ' duration=' + decodedBuffer.duration.toFixed(2) + 's'
      );
    } catch (err) {
      console.error('[NTC-TTS] Playback injection error:', err);
      notifyTtsState(false);
      notifyError('TTS inject error: ' + (err && err.message ? err.message : String(err)));
    }
  }

  // ===================== getUserMedia & enumerateDevices HOOKS =====================

  function extractRequestedDeviceId(constraint) {
    if (!constraint || typeof constraint !== 'object') return null;
    const d = constraint.deviceId;
    if (typeof d === 'string') return d;
    if (d && typeof d === 'object') {
      if (typeof d.exact === 'string') return d.exact;
      if (typeof d.ideal === 'string') return d.ideal;
    }
    return null;
  }

  async function interceptedGetUserMedia(constraints) {
    if (!constraints || typeof constraints !== 'object') {
      return origGetUserMedia(constraints);
    }

    const wantsVideo = Boolean(constraints.video);
    const wantsAudio = Boolean(constraints.audio);

    if (!wantsVideo && !wantsAudio) {
      return origGetUserMedia(constraints);
    }

    console.log(
      '[NTC] Intercepted getUserMedia(video=' + wantsVideo + ', audio=' + wantsAudio +
      ', cam=' + state.mode + ', audioMode=' + state.audioMode + ')'
    );

    if (wantsVideo) {
      const reqDeviceId = extractRequestedDeviceId(constraints.video);
      if (reqDeviceId === VIRTUAL_DEVICE_ID && state.mode !== 'text' && state.mode !== 'media') {
        state.mode = 'text';
        notifyModeFromWeb('text');
      }
    }

    const combined = new MediaStream();
    if (wantsAudio) {
      const audioTrack = await acquireProxyAudioTrack();
      combined.addTrack(audioTrack);
    }
    if (wantsVideo) {
      const videoTrack = acquireProxyVideoTrack();
      combined.addTrack(videoTrack);
    }
    return combined;
  }

  async function interceptedEnumerateDevices() {
    const devices = await origEnumerateDevices();
    const out = devices.slice();
    if (!out.some(function (d) { return d && d.deviceId === VIRTUAL_DEVICE_ID; })) {
      out.push({
        deviceId: VIRTUAL_DEVICE_ID,
        kind: 'videoinput',
        label: 'Virtual Text & Media Camera',
        groupId: VIRTUAL_GROUP_ID,
        toJSON: function () {
          return {
            deviceId: VIRTUAL_DEVICE_ID,
            kind: 'videoinput',
            label: 'Virtual Text & Media Camera',
            groupId: VIRTUAL_GROUP_ID
          };
        }
      });
    }
    if (!out.some(function (d) { return d && d.deviceId === VIRTUAL_MIC_ID; })) {
      out.push({
        deviceId: VIRTUAL_MIC_ID,
        kind: 'audioinput',
        label: 'Virtual Silent TTS Mic',
        groupId: VIRTUAL_MIC_GROUP,
        toJSON: function () {
          return {
            deviceId: VIRTUAL_MIC_ID,
            kind: 'audioinput',
            label: 'Virtual Silent TTS Mic',
            groupId: VIRTUAL_MIC_GROUP
          };
        }
      });
    }
    return out;
  }

  if (mediaDevices && origGetUserMedia) {
    mediaDevices.getUserMedia = interceptedGetUserMedia;
    try {
      if (window.MediaDevices && window.MediaDevices.prototype) {
        window.MediaDevices.prototype.getUserMedia = interceptedGetUserMedia;
      }
    } catch (_) {}
  }

  if (mediaDevices && origEnumerateDevices) {
    mediaDevices.enumerateDevices = interceptedEnumerateDevices;
    try {
      if (window.MediaDevices && window.MediaDevices.prototype) {
        window.MediaDevices.prototype.enumerateDevices = interceptedEnumerateDevices;
      }
    } catch (_) {}
  }

  // ===================== WEBRTC OUTBOUND TELEMETRY =====================

  const trackedPcs = new Set();
  const OrigRTCPeerConnection = window.RTCPeerConnection;
  if (typeof OrigRTCPeerConnection === 'function') {
    const WrappedPC = function (...args) {
      const pc = new OrigRTCPeerConnection(...args);
      trackedPcs.add(pc);
      pc.addEventListener('connectionstatechange', function () {
        if (pc.connectionState === 'closed' || pc.connectionState === 'failed') {
          trackedPcs.delete(pc);
        }
      });
      return pc;
    };
    WrappedPC.prototype = OrigRTCPeerConnection.prototype;
    Object.setPrototypeOf(WrappedPC, OrigRTCPeerConnection);
    window.RTCPeerConnection = WrappedPC;

    window.setInterval(function () {
      if (trackedPcs.size === 0 || (activeProxyVideoTracks.size === 0 && activeProxyAudioTracks.size === 0)) return;
      trackedPcs.forEach(function (pc) {
        if (pc.connectionState !== 'connected') return;
        pc.getStats().then(function (stats) {
          let bestW = 0, bestH = 0, totalFrames = 0, bestFps = 0, videoBytes = 0;
          let audioPackets = 0, audioBytes = 0;
          stats.forEach(function (rep) {
            if (rep.type === 'outbound-rtp' && rep.kind === 'video') {
              totalFrames += (rep.framesEncoded || 0);
              videoBytes += (rep.bytesSent || 0);
              if ((rep.frameWidth || 0) > bestW) {
                bestW = rep.frameWidth || 0;
                bestH = rep.frameHeight || 0;
              }
              if ((rep.framesPerSecond || 0) > bestFps) {
                bestFps = Math.round(rep.framesPerSecond || 0);
              }
            } else if (rep.type === 'outbound-rtp' && rep.kind === 'audio') {
              audioPackets += (rep.packetsSent || 0);
              audioBytes += (rep.bytesSent || 0);
            }
          });
          if (totalFrames > 0 || audioPackets > 0) {
            const txInfo = totalFrames > 0 ? (bestW + 'x' + bestH + ' · ' + bestFps + 'fps') : 'AUDIO LIVE';
            console.log(
              '[NTC-TX] cam=' + state.mode + ' aud=' + state.audioMode +
              ' vid=' + bestW + 'x' + bestH + '@' + bestFps + 'fps(' + totalFrames + 'f,' + videoBytes + 'B)' +
              ' audio=(' + audioPackets + 'p,' + audioBytes + 'B)'
            );
            notifyStreamState(txInfo);
          }
        }).catch(function () {});
      });
    }, 3000);
  }

  // ===================== NATIVE CONTROL API =====================

  window.__NTC__ = {
    _installed: true,

    setMode: function (mode) {
      if (mode !== 'text' && mode !== 'media' && mode !== 'front' && mode !== 'back') return;
      state.mode = mode;
      persistSessionState();
      if (mode === 'text' || mode === 'media') {
        stopRealCameraNow();
      }
      syncMediaPlayback();
      renderFrame();
      syncRealCamera();
      notifyStreamState();
      console.log('[NTC] setMode=' + mode + ' mediaKind=' + state.mediaKind);
    },

    setMedia: function (url, kind, sizeBytes) {
      loadMediaIntoElements(url, kind, sizeBytes);
      state.mode = 'media';
      persistSessionState();
      stopRealCameraNow();
      syncMediaPlayback();
      renderFrame();
      notifyStreamState();
    },

    setMediaOptions: function (opts) {
      if (!opts || typeof opts !== 'object') return;
      if (typeof opts.playing === 'boolean') state.videoPlaying = opts.playing;
      if (typeof opts.videoAudio === 'boolean') state.videoAudio = opts.videoAudio;
      if (typeof opts.fill === 'boolean') state.mediaFill = opts.fill;
      if (typeof opts.loop === 'boolean') state.videoLoop = opts.loop;
      persistSessionState();
      syncMediaPlayback();
      renderFrame();
    },

    replayVideo: function () {
      if (state.mediaKind !== 'video' || !mediaVideo || !mediaVideo.src) return;
      state.mode = 'media';
      state.videoPlaying = true;
      stopRealCameraNow();
      stopSyncedVideoAudio();
      try { mediaVideo.currentTime = 0; } catch (_) {}
      mediaVideo.loop = Boolean(state.videoLoop);
      mediaVideo.play().then(function () {
        if (videoAudioBuffer) {
          startSyncedVideoAudio(true);
        } else if (isDirectVideoStream && !isDecodingVideoAudio && state.videoAudio) {
          ensureAudioMixer();
          connectMediaVideoElementFallback();
        }
      }).catch(function (e) {
        console.warn('[NTC-MEDIA] replayVideo warning:', e && e.message ? e.message : e);
      });
      renderFrame();
      notifyStreamState();
      console.log('[NTC-MEDIA] Replaying video from 0.00s');
    },

    setAudioMode: function (audioMode) {
      if (audioMode !== 'tts' && audioMode !== 'both' && audioMode !== 'mic') return;
      state.audioMode = audioMode;
      persistSessionState();
      syncRealMic();
      notifyStreamState();
      console.log('[NTC-AUDIO] setAudioMode=' + audioMode);
    },

    setText: function (text) {
      state.text = typeof text === 'string' ? text : '';
      persistSessionState();
      renderFrame();
      console.log('[NTC] setText len=' + state.text.length + ' mode=' + state.mode);
    },

    setWriting: function (writing) {
      const next = Boolean(writing);
      if (state.isWriting !== next) {
        state.isWriting = next;
        renderFrame();
        console.log('[NTC] setWriting=' + next);
      }
    },

    setStyle: function (styleObj) {
      if (!styleObj || typeof styleObj !== 'object') return;
      if (styleObj.theme && THEMES[styleObj.theme]) state.theme = styleObj.theme;
      if (styleObj.fontSize) state.fontSize = styleObj.fontSize;
      if (typeof styleObj.mirror === 'boolean') state.mirror = styleObj.mirror;
      if (typeof styleObj.showCursor === 'boolean') state.showCursor = styleObj.showCursor;
      persistSessionState();
      renderFrame();
    },

    playTtsBase64: function (b64, utteranceId) {
      return playTtsBase64(b64, utteranceId || '');
    },

    stopTts: function () {
      if (activeTtsNode) {
        try {
          activeTtsNode.onended = null;
          activeTtsNode.stop();
          activeTtsNode.disconnect();
        } catch (_) {}
        activeTtsNode = null;
      }
      notifyTtsState(false);
      renderFrame();
    },

    getState: function () {
      return {
        mode: state.mode,
        audioMode: state.audioMode,
        mediaKind: state.mediaKind,
        text: state.text,
        isWriting: state.isWriting,
        videoAudio: state.videoAudio,
        theme: state.theme,
        fontSize: state.fontSize,
        mirror: state.mirror,
        activeVideoTracks: activeProxyVideoTracks.size,
        activeAudioTracks: activeProxyAudioTracks.size,
        isTtsSpeaking: isTtsSpeaking
      };
    }
  };

  console.log(
    '[NTC] Virtual Cam + Media + Synced Video Audio + Silent TTS hook installed at document start (cam=' +
    state.mode + ', audio=' + state.audioMode + ', vidAudio=' + state.videoAudio + ')'
  );
})();
