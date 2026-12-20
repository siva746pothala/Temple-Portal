document.addEventListener("DOMContentLoaded", () => {
  const mainContent = document.getElementById("main-content");
  const navLinks = document.querySelectorAll(".nav-links a[data-nav]");

  function setActiveLink(urlPath) {
    navLinks.forEach(link => {
      const linkPath = new URL(link.href).pathname;
      link.classList.toggle("active", linkPath === urlPath);
    });
  }

  async function loadPartial(url, pushHistory = true) {
    try {
      const response = await fetch(url, { headers: { "X-Partial": "true" } });
      if (!response.ok) {
        window.location.href = url;
        return;
      }
      mainContent.innerHTML = await response.text();
      if (pushHistory) {
        window.history.pushState({ url }, "", url);
      }
      setActiveLink(new URL(url, window.location.origin).pathname);
      window.scrollTo({ top: 0, behavior: "smooth" });
    } catch (e) {
      window.location.href = url;
    }
  }

  navLinks.forEach(link => {
    link.addEventListener("click", (e) => {
      e.preventDefault();
      loadPartial(link.href, true);
    });
  });

  window.addEventListener("popstate", () => loadPartial(window.location.href, false));
});

// Open date picker calendar when clicking anywhere inside a date input
document.addEventListener("click", (e) => {
  const input = e.target;
  if (input && input.tagName === "INPUT" && input.type === "date" && typeof input.showPicker === "function") {
    try {
      input.showPicker();
    } catch (_) {
      // Ignore if picker is already open or blocked
    }
  }
});

// Preserve scroll position after form submit on Admin Dashboard
document.addEventListener("submit", (e) => {
  if (e.target && e.target.tagName === "FORM") {
    sessionStorage.setItem("temple_scroll_y", String(window.scrollY));
    sessionStorage.setItem("temple_scroll_path", window.location.pathname);
  }
});

document.addEventListener("DOMContentLoaded", () => {
  const savedY = sessionStorage.getItem("temple_scroll_y");
  const savedPath = sessionStorage.getItem("temple_scroll_path");
  if (savedY !== null && savedPath === window.location.pathname) {
    window.scrollTo({ top: parseInt(savedY, 10) || 0, behavior: "instant" });
    sessionStorage.removeItem("temple_scroll_y");
    sessionStorage.removeItem("temple_scroll_path");
  }
});

// Auto-rotating hero background slideshow (cycles every 5s when multiple images exist)
function initHeroSlideshow() {
  const slides = document.querySelectorAll(".hero-slide");
  if (slides.length <= 1) return;
  let idx = 0;
  slides[0].classList.add("active");
  setInterval(() => {
    slides[idx].classList.remove("active");
    idx = (idx + 1) % slides.length;
    slides[idx].classList.add("active");
  }, 5000);
}

document.addEventListener("DOMContentLoaded", initHeroSlideshow);

// Draggable Floating Darshan & Harathi Mini-Card
function initFloatingDarshan() {
  const card = document.getElementById("floating-darshan");
  const handle = document.getElementById("floating-darshan-handle");
  const closeBtn = document.getElementById("darshan-close");
  const audioBtn = document.getElementById("darshan-audio-toggle");
  const audio = document.getElementById("darshan-audio");
  if (!card || !handle) return;

  if (closeBtn) {
    closeBtn.addEventListener("click", () => {
      if (audio) audio.pause();
      card.classList.add("is-hidden");
    });
  }

  if (audioBtn && audio) {
    audio.volume = 1.0;
    audio.muted = false;

    const tryAutoPlay = () => {
      audio.play().then(() => {
        audioBtn.innerHTML = "&#128266;";
        audioBtn.title = "Mute Sound";
      }).catch(() => {
        // Browser blocked autoplay until first user gesture
      });
    };

    tryAutoPlay();
    document.addEventListener("click", function startOnce(e) {
      if (e.target === audioBtn || e.target === closeBtn) return;
      if (audio.paused && !card.classList.contains("is-hidden")) {
        tryAutoPlay();
      }
      document.removeEventListener("click", startOnce);
    });

    audioBtn.addEventListener("click", () => {
      if (audio.paused) {
        audio.muted = false;
        audio.volume = 1.0;
        audio.play().then(() => {
          audioBtn.innerHTML = "&#128266;";
          audioBtn.title = "Mute Sound";
        }).catch((err) => {
          console.warn("Audio playback failed:", err);
        });
      } else {
        audio.pause();
        audioBtn.innerHTML = "&#128263;";
        audioBtn.title = "Unmute Sound";
      }
    });
  }

  let dragging = false;
  let offsetX = 0;
  let offsetY = 0;

  handle.addEventListener("mousedown", (e) => {
    if (e.target.tagName === "BUTTON") return;
    dragging = true;
    const rect = card.getBoundingClientRect();
    offsetX = e.clientX - rect.left;
    offsetY = e.clientY - rect.top;
    card.style.right = "auto";
    card.style.bottom = "auto";
    card.style.left = rect.left + "px";
    card.style.top = rect.top + "px";
  });

  document.addEventListener("mousemove", (e) => {
    if (!dragging) return;
    const x = Math.max(0, Math.min(window.innerWidth - card.offsetWidth, e.clientX - offsetX));
    const y = Math.max(0, Math.min(window.innerHeight - card.offsetHeight, e.clientY - offsetY));
    card.style.left = x + "px";
    card.style.top = y + "px";
  });

  document.addEventListener("mouseup", () => {
    dragging = false;
  });
}

document.addEventListener("DOMContentLoaded", initFloatingDarshan);
