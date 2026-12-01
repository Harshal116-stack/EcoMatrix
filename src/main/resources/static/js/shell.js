document.addEventListener('DOMContentLoaded', function () {
  // --- Sidebar & Mobile Nav ---
  var sidebar = document.getElementById('sidebar');
  var overlay = document.getElementById('sidebarOverlay');
  var mobileBtn = document.getElementById('mobileMenuBtn');
  var toggleBtn = document.getElementById('sidebarToggle');
  
  if (mobileBtn && sidebar && overlay) {
    mobileBtn.addEventListener('click', function () { 
      sidebar.classList.add('mobile-open'); 
      overlay.classList.add('show'); 
    });
    overlay.addEventListener('click', function () { 
      sidebar.classList.remove('mobile-open'); 
      overlay.classList.remove('show'); 
    });
  }
  
  if (toggleBtn && sidebar) {
    toggleBtn.addEventListener('click', function () { 
      sidebar.classList.toggle('collapsed'); 
    });
  }

  // --- Profile & Dropdown Menus ---
  function wireDropdown(btnId, panelId) {
    var btn = document.getElementById(btnId);
    var panel = document.getElementById(panelId);
    if (!btn || !panel) return;
    btn.addEventListener('click', function (e) {
      e.stopPropagation();
      document.querySelectorAll('.dropdown-panel').forEach(function (p) { 
        if (p !== panel) p.classList.remove('open'); 
      });
      panel.classList.toggle('open');
    });
    document.addEventListener('click', function (e) { 
      if (!panel.contains(e.target)) panel.classList.remove('open'); 
    });
  }
  wireDropdown('profileBtn', 'profilePanel');

  // --- Theme Toggle with LocalStorage & Icon Sync ---
  var themeBtn = document.getElementById('themeToggleBtn');
  var dropdownThemeToggle = document.getElementById('dropdownThemeToggle');
  var savedTheme = localStorage.getItem('ecomatrix_theme');
  
  function applyTheme(isDark) {
    if (isDark) {
      document.body.classList.add('dark');
      document.documentElement.setAttribute('data-theme', 'dark');
      if (themeBtn) themeBtn.innerHTML = '<i class="fa-solid fa-sun" style="color:#F1C40F;"></i>';
    } else {
      document.body.classList.remove('dark');
      document.documentElement.removeAttribute('data-theme');
      if (themeBtn) themeBtn.innerHTML = '<i class="fa-solid fa-moon"></i>';
    }
  }

  if (savedTheme === 'dark') {
    applyTheme(true);
  }

  function toggleTheme() {
    var isDark = !document.body.classList.contains('dark');
    applyTheme(isDark);
    localStorage.setItem('ecomatrix_theme', isDark ? 'dark' : 'light');
  }

  if (themeBtn) themeBtn.addEventListener('click', toggleTheme);
  if (dropdownThemeToggle) dropdownThemeToggle.addEventListener('click', function(e) { e.preventDefault(); toggleTheme(); });

  // --- Keyboard Shortcut for Global Search (Cmd+K / Ctrl+K) ---
  var globalSearch = document.getElementById('globalSearchInput');
  document.addEventListener('keydown', function(e) {
    if ((e.metaKey || e.ctrlKey) && e.key === 'k') {
      e.preventDefault();
      if (globalSearch) globalSearch.focus();
    }
  });

  // --- Dynamic Time-of-Day Personal Greeting ---
  var greetingElements = document.querySelectorAll('.dyn-greeting');
  if (greetingElements.length > 0) {
    var hour = new Date().getHours();
    var greeting = "Welcome back";
    var icon = "fa-sun";
    if (hour >= 4 && hour < 12) {
      greeting = "Good morning";
      icon = "fa-cloud-sun";
    } else if (hour >= 12 && hour < 17) {
      greeting = "Good afternoon";
      icon = "fa-sun";
    } else if (hour >= 17 && hour < 22) {
      greeting = "Good evening";
      icon = "fa-cloud-moon";
    } else {
      greeting = "Working late";
      icon = "fa-moon";
    }
    greetingElements.forEach(function (el) {
      el.innerHTML = '<i class="fa-solid ' + icon + '" style="margin-right:6px; color:var(--leaf-500);"></i>' + greeting;
    });
  }

  // --- Interactive Green Credit Calculator ---
  var calcForm = document.getElementById('greenCreditCalcForm');
  if (calcForm) {
    var residueSelect = document.getElementById('calcResidueType');
    var qtyInput = document.getElementById('calcQuantity');
    
    var factors = {
      'Rice Straw': 1.52,
      'Rice Husk': 1.46,
      'Cotton Stalks': 1.40,
      'Wheat Straw': 1.35,
      'Mustard Husk': 1.28,
      'Sugarcane Bagasse': 1.20,
      'Coconut Shell': 1.15
    };

    function recalculate() {
      var crop = residueSelect ? residueSelect.value : 'Rice Straw';
      var factor = factors[crop] || 1.35;
      var qtyKg = parseFloat(qtyInput ? qtyInput.value : 0) || 0;
      var qtyTons = qtyKg / 1000.0;

      var co2SavedTons = qtyTons * factor;
      var greenCredits = Math.round(co2SavedTons * 10.0 * 1.15);
      var pmPreventedKg = (qtyTons * 3.2).toFixed(1);
      var estimatedValuationRs = Math.round(greenCredits * 350);

      var elCredits = document.getElementById('outCredits');
      var elCo2 = document.getElementById('outCo2');
      var elPm = document.getElementById('outPm');
      var elValue = document.getElementById('outValue');
      var elTier = document.getElementById('outTier');

      if (elCredits) elCredits.innerText = greenCredits.toLocaleString();
      if (elCo2) elCo2.innerText = co2SavedTons.toFixed(2) + ' t';
      if (elPm) elPm.innerText = pmPreventedKg + ' kg';
      if (elValue) elValue.innerText = '₹' + estimatedValuationRs.toLocaleString();

      if (elTier) {
        if (greenCredits >= 1000) {
          elTier.className = 'user-tier-badge tier-badge-platinum';
          elTier.innerHTML = '<i class="fa-solid fa-gem"></i> Platinum Tier';
        } else if (greenCredits >= 500) {
          elTier.className = 'user-tier-badge tier-badge-gold';
          elTier.innerHTML = '<i class="fa-solid fa-crown"></i> Gold Tier';
        } else if (greenCredits >= 250) {
          elTier.className = 'user-tier-badge tier-badge-silver';
          elTier.innerHTML = '<i class="fa-solid fa-award"></i> Silver Tier';
        } else {
          elTier.className = 'user-tier-badge tier-badge-bronze';
          elTier.innerHTML = '<i class="fa-solid fa-seedling"></i> Bronze Tier';
        }
      }
    }

    if (residueSelect) residueSelect.addEventListener('change', recalculate);
    if (qtyInput) qtyInput.addEventListener('input', recalculate);
    recalculate();
  }
});
