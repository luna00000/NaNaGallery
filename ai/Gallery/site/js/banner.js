/* ==================== Banner 轮播模块 ==================== */
var Banner = (function() {
  var currentIndex = 0;
  var timer = null;
  var INTERVAL = 5000;

  function init() {
    var track = document.getElementById('bannerTrack');
    var indicators = document.getElementById('bannerIndicators');
    if (!track || !BANNER_ITEMS || BANNER_ITEMS.length === 0) return;

    // 渲染轮播图
    BANNER_ITEMS.forEach(function(item, index) {
      var slide = document.createElement('div');
      slide.className = 'banner-slide';
      slide.innerHTML =
        '<img src="' + R2_BASE + '/' + item.category + '/' + encodeURIComponent(item.file) + '" alt="' + item.title + '">' +
        '<div class="banner-overlay">' +
        '  <h3>' + item.title + '</h3>' +
        '  <span>' + (CATEGORIES[item.category] || '') + '</span>' +
        '</div>';
      track.appendChild(slide);

      // 指示器
      var dot = document.createElement('button');
      dot.className = 'banner-dot' + (index === 0 ? ' active' : '');
      dot.addEventListener('click', function() {
        goTo(index);
        resetTimer();
      });
      indicators.appendChild(dot);
    });

    // 启动自动轮播
    startTimer();
  }

  function goTo(index) {
    currentIndex = index;
    var track = document.getElementById('bannerTrack');
    track.style.transform = 'translateX(-' + (currentIndex * 100) + '%)';

    // 更新指示器
    var dots = document.querySelectorAll('.banner-dot');
    dots.forEach(function(dot, i) {
      dot.classList.toggle('active', i === currentIndex);
    });
  }

  function next() {
    var nextIndex = (currentIndex + 1) % BANNER_ITEMS.length;
    goTo(nextIndex);
  }

  function startTimer() {
    timer = setInterval(next, INTERVAL);
  }

  function resetTimer() {
    clearInterval(timer);
    startTimer();
  }

  return { init: init };
})();
