/* ==================== 名人名言模块 ==================== */
var QuotesModule = (function() {
  function init() {
    var container = document.getElementById('quotesContainer');
    if (!container || !QUOTES || QUOTES.length === 0) return;

    // 随机选取 2 条名言
    var selected = getRandomQuotes(2);

    container.innerHTML = '';
    selected.forEach(function(quote) {
      var item = document.createElement('div');
      item.className = 'quote-item';
      item.innerHTML =
        '<p class="quote-text">' + quote.text + '</p>' +
        '<p class="quote-author">' + quote.author + '</p>';
      container.appendChild(item);
    });
  }

  function getRandomQuotes(count) {
    var shuffled = QUOTES.slice();
    // Fisher-Yates 洗牌
    for (var i = shuffled.length - 1; i > 0; i--) {
      var j = Math.floor(Math.random() * (i + 1));
      var temp = shuffled[i];
      shuffled[i] = shuffled[j];
      shuffled[j] = temp;
    }
    return shuffled.slice(0, Math.min(count, shuffled.length));
  }

  return { init: init };
})();
