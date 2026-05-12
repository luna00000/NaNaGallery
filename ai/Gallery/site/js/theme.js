/* ==================== 主题切换模块 ==================== */
var ThemeSwitcher = (function() {
  var STORAGE_KEY = 'gallery-theme';
  var DEFAULT_THEME = 'modern';

  function init() {
    // 恢复保存的主题（head中的脚本已处理，这里确保按钮状态同步）
    var current = getCurrentTheme();
    updateButtonState(current);

    // 绑定按钮点击事件
    var buttons = document.querySelectorAll('.theme-btn');
    buttons.forEach(function(btn) {
      btn.addEventListener('click', function() {
        var theme = btn.getAttribute('data-theme-target');
        setTheme(theme);
      });
    });
  }

  function getCurrentTheme() {
    return document.documentElement.getAttribute('data-theme') || DEFAULT_THEME;
  }

  function setTheme(theme) {
    document.documentElement.setAttribute('data-theme', theme);
    localStorage.setItem(STORAGE_KEY, theme);
    updateButtonState(theme);
  }

  function updateButtonState(theme) {
    var buttons = document.querySelectorAll('.theme-btn');
    buttons.forEach(function(btn) {
      if (btn.getAttribute('data-theme-target') === theme) {
        btn.classList.add('active');
      } else {
        btn.classList.remove('active');
      }
    });
  }

  return { init: init, getCurrentTheme: getCurrentTheme };
})();
