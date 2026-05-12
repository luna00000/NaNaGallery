/* ==================== 作品画廊模块 ==================== */
var Gallery = (function() {
  var currentCategory = 'watercolor';

  function init() {
    // 绑定 Tab 点击事件
    var tabs = document.querySelectorAll('.tab-btn');
    tabs.forEach(function(tab) {
      tab.addEventListener('click', function() {
        var category = tab.getAttribute('data-category');
        switchCategory(category);
      });
    });

    // 默认渲染第一个分类
    renderGrid(currentCategory);
  }

  function switchCategory(category) {
    currentCategory = category;

    // 更新 Tab 激活状态
    var tabs = document.querySelectorAll('.tab-btn');
    tabs.forEach(function(tab) {
      tab.classList.toggle('active', tab.getAttribute('data-category') === category);
    });

    // 渲染对应分类的作品
    renderGrid(category);
  }

  function renderGrid(category) {
    var grid = document.getElementById('galleryGrid');
    if (!grid) return;

    var works = WORKS[category] || [];
    grid.innerHTML = '';

    works.forEach(function(work, index) {
      var item = document.createElement('div');
      item.className = 'gallery-item';
      item.setAttribute('data-category', category);
      item.setAttribute('data-index', index);

      item.innerHTML =
        '<img src="' + R2_BASE + '/' + category + '/' + encodeURIComponent(work.file) + '" ' +
        'alt="' + work.title + '" ' +
        'loading="lazy">' +
        '<div class="gallery-item-title">' + work.title + '</div>';

      // 点击打开 Lightbox
      item.addEventListener('click', function() {
        if (typeof Lightbox !== 'undefined') {
          Lightbox.open(category, index);
        }
      });

      grid.appendChild(item);
    });
  }

  function getCurrentCategory() {
    return currentCategory;
  }

  return { init: init, getCurrentCategory: getCurrentCategory };
})();
