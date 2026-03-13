/* ═══════════════════════════════════════════════
   NAKSHEE — Main JavaScript
═══════════════════════════════════════════════ */

document.addEventListener('DOMContentLoaded', function () {

  // ── HERO SLIDER ──────────────────────────────────
  const slides = document.querySelectorAll('.hero-slide');
  const dots   = document.querySelectorAll('.dot');
  let current  = 0;
  let timer;

  function goTo(n) {
    slides[current]?.classList.remove('active');
    dots[current]?.classList.remove('active');
    current = (n + slides.length) % slides.length;
    slides[current]?.classList.add('active');
    dots[current]?.classList.add('active');
  }

  function startAutoplay() {
    timer = setInterval(() => goTo(current + 1), 4500);
  }

  if (slides.length) {
    document.getElementById('heroNext')?.addEventListener('click', () => { clearInterval(timer); goTo(current + 1); startAutoplay(); });
    document.getElementById('heroPrev')?.addEventListener('click', () => { clearInterval(timer); goTo(current - 1); startAutoplay(); });
    dots.forEach((d, i) => d.addEventListener('click', () => { clearInterval(timer); goTo(i); startAutoplay(); }));
    startAutoplay();
  }

  // ── SEARCH BAR TOGGLE ────────────────────────────
  const searchToggle = document.getElementById('searchToggle');
  const searchClose  = document.getElementById('searchClose');
  const searchBar    = document.getElementById('searchBar');

  searchToggle?.addEventListener('click', () => {
    searchBar.classList.toggle('open');
    if (searchBar.classList.contains('open')) {
      searchBar.querySelector('input')?.focus();
    }
  });
  searchClose?.addEventListener('click', () => searchBar?.classList.remove('open'));

  // ── MOBILE MENU TOGGLE ───────────────────────────
  const menuToggle = document.getElementById('menuToggle');
  const navMenu    = document.getElementById('navMenu');

  menuToggle?.addEventListener('click', () => {
    navMenu?.classList.toggle('open');
    // create overlay
    let overlay = document.getElementById('menuOverlay');
    if (!overlay) {
      overlay = document.createElement('div');
      overlay.id = 'menuOverlay';
      overlay.style.cssText = 'position:fixed;inset:0;background:rgba(0,0,0,0.5);z-index:9997;';
      document.body.appendChild(overlay);
      overlay.addEventListener('click', () => {
        navMenu?.classList.remove('open');
        overlay.remove();
      });
    } else {
      overlay.remove();
    }
  });

  // ── STICKY NAVBAR on scroll ──────────────────────
  const mainNav = document.getElementById('mainNav');
  let lastScroll = 0;
  window.addEventListener('scroll', () => {
    const y = window.scrollY;
    if (mainNav) {
      mainNav.style.boxShadow = y > 40 ? '0 4px 20px rgba(0,0,0,0.12)' : '';
    }
    lastScroll = y;
  }, { passive: true });

  // ── FLASH MESSAGE AUTO-HIDE ──────────────────────
  document.querySelectorAll('.alert').forEach(el => {
    setTimeout(() => { el.style.transition = 'opacity 0.5s'; el.style.opacity = '0'; setTimeout(() => el.remove(), 500); }, 4000);
  });

  // ── ADD TO CART SUCCESS FEEDBACK ────────────────
  document.querySelectorAll('.add-to-cart-form').forEach(form => {
    form.addEventListener('submit', function(e) {
      const btn = this.querySelector('button[type=submit]');
      if (btn) {
        const original = btn.textContent;
        btn.textContent = '✓ Added!';
        btn.style.background = '#2d8a4e';
        setTimeout(() => { btn.textContent = original; btn.style.background = ''; }, 1800);
      }
    });
  });

  // ── IMAGE LAZY LOAD with IntersectionObserver ────
  if ('IntersectionObserver' in window) {
    const imgObserver = new IntersectionObserver((entries) => {
      entries.forEach(entry => {
        if (entry.isIntersecting) {
          const img = entry.target;
          if (img.dataset.src) { img.src = img.dataset.src; img.removeAttribute('data-src'); }
          imgObserver.unobserve(img);
        }
      });
    }, { rootMargin: '100px' });
    document.querySelectorAll('img[loading="lazy"]').forEach(img => imgObserver.observe(img));
  }

  // ── SCROLL-REVEAL ANIMATION ──────────────────────
  const revealObs = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        entry.target.classList.add('revealed');
        revealObs.unobserve(entry.target);
      }
    });
  }, { threshold: 0.1 });

  document.querySelectorAll('.product-card, .category-card, .blog-card, .testimonial-card').forEach(el => {
    el.style.opacity = '0';
    el.style.transform = 'translateY(20px)';
    el.style.transition = 'opacity 0.4s ease, transform 0.4s ease';
    revealObs.observe(el);
  });

  document.querySelectorAll('.revealed').forEach(el => {
    el.style.opacity = '1';
    el.style.transform = 'translateY(0)';
  });

  // Simple: just reveal all on load if IntersectionObserver fires quickly
  setTimeout(() => {
    document.querySelectorAll('.product-card, .category-card, .blog-card, .testimonial-card').forEach(el => {
      el.style.opacity = '1';
      el.style.transform = 'translateY(0)';
    });
  }, 300);

  // ── BACK TO TOP ──────────────────────────────────
  const backToTop = document.createElement('button');
  backToTop.innerHTML = '<i class="fas fa-chevron-up"></i>';
  backToTop.setAttribute('aria-label', 'Back to top');
  backToTop.style.cssText = `
    position:fixed; bottom:24px; right:24px; width:44px; height:44px;
    border-radius:50%; background:var(--primary); color:#fff; border:none;
    font-size:16px; cursor:pointer; box-shadow:0 4px 12px rgba(0,0,0,0.2);
    display:flex; align-items:center; justify-content:center;
    opacity:0; transition:opacity 0.3s; z-index:900; pointer-events:none;
  `;
  document.body.appendChild(backToTop);
  window.addEventListener('scroll', () => {
    const show = window.scrollY > 400;
    backToTop.style.opacity = show ? '1' : '0';
    backToTop.style.pointerEvents = show ? 'auto' : 'none';
  }, { passive: true });
  backToTop.addEventListener('click', () => window.scrollTo({ top: 0, behavior: 'smooth' }));

  // ── SIZE GUIDE MODAL (basic) ─────────────────────
  document.querySelectorAll('.size-guide-link').forEach(link => {
    link.addEventListener('click', function(e) {
      e.preventDefault();
      const modal = document.createElement('div');
      modal.style.cssText = 'position:fixed;inset:0;background:rgba(0,0,0,0.6);z-index:9999;display:flex;align-items:center;justify-content:center;';
      modal.innerHTML = `
        <div style="background:#fff;border-radius:12px;padding:32px;max-width:480px;width:90%;max-height:80vh;overflow-y:auto;">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:20px;">
            <h3 style="font-family:'Playfair Display',serif;font-size:1.2rem;">Size Guide</h3>
            <button onclick="this.closest('div[style]').parentElement.remove()" style="background:none;border:none;font-size:20px;cursor:pointer;">×</button>
          </div>
          <table style="width:100%;border-collapse:collapse;font-size:13px;">
            <thead><tr style="background:#f5f5f5;"><th style="padding:8px;border:1px solid #e8e8e8;">Size</th><th style="padding:8px;border:1px solid #e8e8e8;">Bust (in)</th><th style="padding:8px;border:1px solid #e8e8e8;">Waist (in)</th><th style="padding:8px;border:1px solid #e8e8e8;">Hip (in)</th></tr></thead>
            <tbody>
              <tr><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">XS</td><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">32</td><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">26</td><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">35</td></tr>
              <tr style="background:#f9f9f9;"><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">S</td><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">34</td><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">28</td><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">37</td></tr>
              <tr><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">M</td><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">36</td><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">30</td><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">39</td></tr>
              <tr style="background:#f9f9f9;"><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">L</td><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">38</td><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">32</td><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">41</td></tr>
              <tr><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">XL</td><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">40</td><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">34</td><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">43</td></tr>
              <tr style="background:#f9f9f9;"><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">2XL</td><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">42</td><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">36</td><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">45</td></tr>
              <tr><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">3XL</td><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">44</td><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">38</td><td style="padding:8px;border:1px solid #e8e8e8;text-align:center;">47</td></tr>
            </tbody>
          </table>
          <p style="font-size:12px;color:#999;margin-top:12px;">*Measurements are in inches. For best fit, measure over a fitted garment.</p>
        </div>
      `;
      document.body.appendChild(modal);
      modal.addEventListener('click', function(e) { if (e.target === modal) modal.remove(); });
    });
  });

  // ── ANNOUNCEMENT TICKER ──────────────────────────
  const ticker = document.querySelector('.announcement-slider');
  if (ticker) {
    const items = ticker.querySelectorAll('span:not(.sep)');
    let idx = 0;
    if (items.length > 1) {
      setInterval(() => {
        items[idx].style.display = 'none';
        idx = (idx + 1) % items.length;
        items[idx].style.display = 'inline';
      }, 3500);
    }
  }

  console.log('%cNakshee 🎋', 'color:#8B1A1A;font-size:20px;font-weight:bold;font-family:serif');
});
