const TIME_LIMIT = {
      hours: 0,
      minutes: 5,
      seconds: 0,
      milliseconds: 0,
    };
    // ==========================================

    const getInitialMs = () =>
      TIME_LIMIT.hours * 3600000 +
      TIME_LIMIT.minutes * 60000 +
      TIME_LIMIT.seconds * 1000 +
      TIME_LIMIT.milliseconds;

    const clockPanel = document.getElementById('clockPanel');
    const timeDisplay = document.getElementById('timeDisplay');
    const statusBadge = document.getElementById('statusBadge');
    const pauseBtn = document.getElementById('pauseBtn');
    const resetBtn = document.getElementById('resetBtn');

    let remainingMs = getInitialMs();
    let isRunning = false;
    let isPaused = false;
    let lastTick = 0;
    let rafId = null;

    function formatTime(ms) {
      const clamped = Math.max(0, ms);
      const h = Math.floor(clamped / 3600000);
      const m = Math.floor((clamped % 3600000) / 60000);
      const s = Math.floor((clamped % 60000) / 1000);
      const tenths = Math.floor((clamped % 1000) / 100);
      const pad = (n) => String(n).padStart(2, '0');

      return `${pad(h)}:${pad(m)}:${pad(s)}<span class="tenths">.${tenths}</span>`;
    }

    function render() {
      const flagged = remainingMs <= 0;
      const lowTime = remainingMs <= 10000 && !flagged;

      timeDisplay.innerHTML = formatTime(remainingMs);
      clockPanel.classList.toggle('active', isRunning && !isPaused && !flagged);
      clockPanel.classList.toggle('low-time', lowTime && isRunning && !isPaused);
      clockPanel.classList.toggle('flagged', flagged);

      statusBadge.textContent = flagged
        ? 'Time out!'
        : isPaused
          ? 'Paused'
          : isRunning
            ? 'Running'
            : 'Tap to start';

      pauseBtn.disabled = !isRunning || flagged;
      pauseBtn.textContent = isPaused ? 'Resume' : 'Pause';
    }

    function tick(now) {
      if (!isRunning || isPaused) return;
      remainingMs = Math.max(0, remainingMs - (now - lastTick));
      lastTick = now;

      if (remainingMs === 0) isRunning = false;
      render();
      if (isRunning) rafId = requestAnimationFrame(tick);
    }

    function start() {
      if (remainingMs <= 0) return;
      isRunning = true;
      isPaused = false;
      lastTick = performance.now();
      rafId = requestAnimationFrame(tick);
      render();
    }

    function pause() {
      if (!isRunning || remainingMs <= 0) return;
      isPaused = !isPaused;
      if (isPaused) {
        cancelAnimationFrame(rafId);
      } else {
        lastTick = performance.now();
        rafId = requestAnimationFrame(tick);
      }
      render();
    }

    function reset() {
      cancelAnimationFrame(rafId);
      remainingMs = getInitialMs();
      isRunning = false;
      isPaused = false;
      render();
    }

    clockPanel.addEventListener('click', () => (isRunning ? pause() : start()));
    pauseBtn.addEventListener('click', pause);
    resetBtn.addEventListener('click', reset);

    render();