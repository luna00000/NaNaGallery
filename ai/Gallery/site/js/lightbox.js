/* ==================== Lightbox 弹窗模块 ==================== */
var Lightbox = (function() {
  var currentCategory = '';
  var currentIndex = 0;
  var isOpen = false;

  function init() {
    // 关闭按钮
    document.getElementById('lightboxClose').addEventListener('click', close);

    // 点击遮罩关闭
    document.getElementById('lightboxOverlay').addEventListener('click', function(e) {
      if (e.target === this || e.target.classList.contains('lightbox-content')) {
        close();
      }
    });

    // 左右箭头
    document.getElementById('lightboxPrev').addEventListener('click', function(e) {
      e.stopPropagation();
      prev();
    });
    document.getElementById('lightboxNext').addEventListener('click', function(e) {
      e.stopPropagation();
      next();
    });

    // 键盘事件
    document.addEventListener('keydown', function(e) {
      if (!isOpen) return;
      if (e.key === 'Escape') close();
      if (e.key === 'ArrowLeft') prev();
      if (e.key === 'ArrowRight') next();
    });
  }

  function open(category, index) {
    currentCategory = category;
    currentIndex = index;
    isOpen = true;

    updateContent();

    var overlay = document.getElementById('lightboxOverlay');
    overlay.classList.add('active');
    document.body.style.overflow = 'hidden';
  }

  function close() {
    isOpen = false;
    var overlay = document.getElementById('lightboxOverlay');
    overlay.classList.remove('active');
    document.body.style.overflow = '';
  }

  function prev() {
    var works = WORKS[currentCategory] || [];
    if (works.length === 0) return;
    currentIndex = (currentIndex - 1 + works.length) % works.length;
    updateContent();
  }

  function next() {
    var works = WORKS[currentCategory] || [];
    if (works.length === 0) return;
    currentIndex = (currentIndex + 1) % works.length;
    updateContent();
  }

  function updateContent() {
    var works = WORKS[currentCategory] || [];
    if (works.length === 0) return;

    var work = works[currentIndex];
    var img = document.getElementById('lightboxImg');
    var title = document.getElementById('lightboxTitle');
    var frame = document.getElementById('lightboxFrame');

    // 设置图片
    img.src = R2_BASE + '/' + currentCategory + '/' + encodeURIComponent(work.file);
    img.alt = work.title;

    // 设置标题
    title.textContent = work.title;

    // 设置画框样式 class
    frame.className = 'lightbox-frame frame-' + currentCategory;
  }

  return { init: init, open: open, close: close };
})();
