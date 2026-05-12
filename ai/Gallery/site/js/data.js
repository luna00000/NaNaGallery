/* ==================== 作品数据 ==================== */

var R2_BASE = 'https://pub-6f0cf1912bfe4496934e2d1afdb90e8f.r2.dev';

var CATEGORIES = {
  watercolor: '水彩',
  sketch: '素描',
  comic: '条漫',
  pastel: '油画棒',
  digital: '板绘',
  debut: '处女座'
};

var WORKS = {
  watercolor: [
    { id: 'w01', title: '樱桃', file: '樱桃.jpg' },
    { id: 'w02', title: '远望', file: '远望.jpg' },
    { id: 'w03', title: '撑伞', file: '撑伞.jpg' },
    { id: 'w04', title: '读书', file: '读书.jpg' },
    { id: 'w05', title: '喝一杯', file: '喝一杯.jpg' },
    { id: 'w06', title: '女孩', file: '女孩.jpg' },
    { id: 'w07', title: '花团锦簇', file: '花团锦簇.jpg' },
    { id: 'w08', title: '花儿少年', file: '花儿少年.jpg' },
    { id: 'w09', title: '热带植物', file: '热带植物.jpg' },
    { id: 'w10', title: '托腮的女孩', file: '托腮的女孩.JPG' },
    { id: 'w11', title: '请假', file: '请假.JPG' },
    { id: 'w12', title: '我和小路', file: '我和小路.jpg' },
    { id: 'w13', title: 'em', file: 'em.JPG' },
    { id: 'w14', title: '水彩作品', file: 'IMG_E8498.JPG' },
    { id: 'w15', title: '水彩习作1', file: '微信图片_20181025142259.jpg' },
    { id: 'w16', title: '水彩习作2', file: '微信图片_20181210151549.jpg' },
    { id: 'w17', title: '水彩习作3', file: '001 - 副本.jpg' }
  ],

  sketch: [
    { id: 's01', title: '素描作品一', file: '1.jpg' },
    { id: 's02', title: '素描作品二', file: '2.jpg' },
    { id: 's03', title: '素描作品三', file: '3.jpg' },
    { id: 's04', title: '素描作品四', file: '4.jpg' }
  ],

  comic: [
    { id: 'c01', title: '封面', file: '封面.jpg' },
    { id: 'c02', title: '暴力美学', file: '暴力美学.jpg' },
    { id: 'c03', title: '不会', file: '不会.jpg' },
    { id: 'c04', title: '不生气', file: '不生气.jpg' },
    { id: 'c05', title: '没有游不了的泳', file: '没有游不了的泳.jpg' },
    { id: 'c06', title: '难题', file: '难题.jpg' },
    { id: 'c07', title: '难题-会了', file: '难题-会了.jpg' },
    { id: 'c08', title: '难题-我要干嘛', file: '难题-我要干嘛.jpg' },
    { id: 'c09', title: '给你个屁吃', file: '给你个屁吃.jpg' },
    { id: 'c10', title: '没生病', file: '没生病.jpg' },
    { id: 'c11', title: '自我激励', file: '自我激励.jpg' },
    { id: 'c12', title: '影子', file: '影子.jpg' },
    { id: 'c13', title: '影子与你与他', file: '影子与你与他.jpg' },
    { id: 'c14', title: '淋一半', file: '淋一半.jpg' },
    { id: 'c15', title: '音乐会好听', file: '音乐会好听.jpg' },
    { id: 'c16', title: '晚睡强迫症', file: '晚睡强迫症.jpg' },
    { id: 'c17', title: '条漫18', file: '18.jpg' }
  ],

  pastel: [
    { id: 'p01', title: '切洋葱', file: '切洋葱.jpg' },
    { id: 'p02', title: '回家', file: '回家.jpg' },
    { id: 'p03', title: '来吃饭啊', file: '来吃饭啊.jpg' },
    { id: 'p04', title: '黑纱裙', file: '黑纱裙.jpg' },
    { id: 'p05', title: '旗袍', file: '旗袍.jpg' },
    { id: 'p06', title: '骑车', file: '骑车.jpg' },
    { id: 'p07', title: '夏天牛仔短裤', file: '夏天牛仔短裤.jpg' },
    { id: 'p08', title: '一捧花', file: '一捧花.jpg' },
    { id: 'p09', title: '工作的一天', file: '工作的一天.jpg' },
    { id: 'p10', title: '音乐', file: '音乐.jpg' },
    { id: 'p11', title: '油画棒作品1', file: '微信图片_20180703144411.jpg' },
    { id: 'p12', title: '油画棒作品2', file: '微信图片_20180911172114.jpg' },
    { id: 'p13', title: '油画棒作品3', file: '微信图片_20180927112014.jpg' },
    { id: 'p14', title: '油画棒作品4', file: '微信图片_20181025142332.jpg' },
    { id: 'p15', title: '油画棒作品5', file: '微信图片_20191021152346.jpg' }
  ],

  digital: [
    { id: 'd01', title: '等你', file: '等你.jpg' },
    { id: 'd02', title: '鹤与女孩', file: '鹤与女孩.jpg' },
    { id: 'd03', title: '塞班', file: '塞班.jpg' },
    { id: 'd04', title: '焦糖色大衣', file: '焦糖色大衣.jpg' },
    { id: 'd05', title: '秋衣男孩', file: '秋衣男孩.jpg' },
    { id: 'd06', title: '黑色棉服', file: '黑色棉服.jpg' },
    { id: 'd07', title: '半身像', file: '半身像1.jpg' },
    { id: 'd08', title: '炸脖龙', file: '炸脖龙1.jpg' },
    { id: 'd09', title: '鸟窝', file: '鸟窝.jpg' },
    { id: 'd10', title: '自画像', file: '自画像2.2.jpg' },
    { id: 'd11', title: '自画像2', file: '自画像3.2.jpg' },
    { id: 'd12', title: 'bean', file: 'bean.jpg' },
    { id: 'd13', title: 'zsx', file: 'zsx.jpg' },
    { id: 'd14', title: '板绘作品1', file: 'IMG_8205.JPG' },
    { id: 'd15', title: '板绘作品2', file: 'IMG_8206.JPG' },
    { id: 'd16', title: '板绘作品3', file: 'IMG_8207.JPG' },
    { id: 'd17', title: '板绘作品4', file: '微信图片_20181025142228.jpg' },
    { id: 'd18', title: '板绘作品5', file: '微信图片_20191021151945.jpg' },
    { id: 'd19', title: '板绘作品6', file: '微信图片_20191021152010.jpg' },
    { id: 'd20', title: '板绘作品7', file: '微信图片_20191021152026.jpg' },
    { id: 'd21', title: '板绘作品8', file: '微信图片_20191021152033.jpg' },
    { id: 'd22', title: '板绘作品9', file: '微信图片_20200818205355.jpg' },
    { id: 'd23', title: '板绘作品10', file: '微信图片_20200818205409.jpg' },
    { id: 'd24', title: '板绘作品11', file: '微信图片_20200818205415.jpg' },
    { id: 'd25', title: '板绘作品12', file: '微信图片_20200818205421.jpg' }
  ],

  debut: [
    { id: 'f01', title: '处女作1', file: '1036749341.jpg' },
    { id: 'f02', title: '处女作2', file: '1199093872.jpg' },
    { id: 'f03', title: '处女作3', file: '1409273763.jpg' },
    { id: 'f04', title: '处女作4', file: '1455216906.jpg' },
    { id: 'f05', title: '处女作5', file: '1510665654.jpg' },
    { id: 'f06', title: '处女作6', file: '1657473794.jpg' },
    { id: 'f07', title: '处女作7', file: '1729844537.jpg' },
    { id: 'f08', title: '处女作8', file: '242888533.jpg' },
    { id: 'f09', title: '处女作9', file: '42839704.jpg' },
    { id: 'f10', title: '处女作10', file: '549438020.jpg' },
    { id: 'f11', title: '处女作11', file: '656833733.jpg' },
    { id: 'f12', title: '处女作12', file: '849937434.jpg' },
    { id: 'f13', title: '处女作13', file: '882503937.jpg' },
    { id: 'f14', title: '处女作14', file: '926242133.jpg' },
    { id: 'f15', title: '处女作15', file: 'webwxgetmsgimg.jpg' },
    { id: 'f16', title: '处女作16', file: 'webwxgetmsgimg (1).jpg' },
    { id: 'f17', title: '处女作17', file: 'webwxgetmsgimg (2).jpg' },
    { id: 'f18', title: '处女作18', file: 'webwxgetmsgimg (3).jpg' },
    { id: 'f19', title: '处女作19', file: 'webwxgetmsgimg (4).jpg' },
    { id: 'f20', title: '处女作20', file: 'webwxgetmsgimg (5).jpg' },
    { id: 'f21', title: '处女作21', file: 'webwxgetmsgimg (6).jpg' }
  ]
};

/* ==================== Banner 精选作品 ==================== */
var BANNER_ITEMS = [
  { title: '撑伞', category: 'watercolor', file: '撑伞.jpg' },
  { title: '鹤与女孩', category: 'digital', file: '鹤与女孩.jpg' },
  { title: '旗袍', category: 'pastel', file: '旗袍.jpg' },
  { title: '暴力美学', category: 'comic', file: '暴力美学.jpg' },
  { title: '花团锦簇', category: 'watercolor', file: '花团锦簇.jpg' }
];

/* ==================== 名人名言 ==================== */
var QUOTES = [
  { text: '每个孩子都是艺术家，问题在于如何在长大后仍然保持。', author: '巴勃罗·毕加索' },
  { text: '艺术是谎言，但它教会我们认识真理。', author: '巴勃罗·毕加索' },
  { text: '色彩是键盘，眼睛是和弦，灵魂是钢琴的琴弦。', author: '瓦西里·康定斯基' },
  { text: '我梦想着绘画，然后我画下了我的梦。', author: '文森特·梵高' },
  { text: '如果你听到内心有个声音说"你画不了"，那就一定要画，那个声音就会沉默。', author: '文森特·梵高' },
  { text: '艺术不是你所看到的，而是你让别人看到的。', author: '埃德加·德加' },
  { text: '美是到处都有的，只有真诚地去热爱生活，才能发现美。', author: '奥古斯特·罗丹' },
  { text: '绘画是一种感觉的艺术，而非模仿的技巧。', author: '保罗·塞尚' },
  { text: '创造力需要勇气。', author: '亨利·马蒂斯' },
  { text: '简单是终极的复杂。', author: '列奥纳多·达·芬奇' },
  { text: '画画是另一种写日记的方式。', author: '巴勃罗·毕加索' },
  { text: '艺术的目的不是再现外在的表象，而是揭示其内在的意义。', author: '亚里士多德' },
  { text: '没有什么艺术是不带有观念的。', author: '马塞尔·杜尚' },
  { text: '伟大的艺术从模仿开始，以创新结束。', author: '拉尔夫·沃尔多·爱默生' },
  { text: '每一幅肖像画里画的都是艺术家自己。', author: '奥斯卡·王尔德' },
  { text: '灵感确实存在，但它必须在工作时找到你。', author: '巴勃罗·毕加索' },
  { text: '绘画就是用线条思考。', author: '保罗·克利' },
  { text: '我不画梦也不画噩梦，我画自己的现实。', author: '弗里达·卡罗' }
];
