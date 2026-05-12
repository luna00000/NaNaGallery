/* ==================== 应用入口 ==================== */
document.addEventListener('DOMContentLoaded', function() {
  // 1. 初始化主题切换（最先，确保视觉一致性）
  ThemeSwitcher.init();

  // 2. 初始化 Banner 轮播
  Banner.init();

  // 3. 初始化作品画廊（Tab + Grid）
  Gallery.init();

  // 4. 初始化 Lightbox 弹窗
  Lightbox.init();

  // 5. 初始化名人名言
  QuotesModule.init();
});
