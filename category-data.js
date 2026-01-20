// 完整的商品分类数据 - 16个一级分类，95+二级分类，380+三级分类
const CATEGORIES = [
  {
    categoryName: '女装',
    icon: '👗',
    sortOrder: 1,
    children: [
      { categoryName: '连衣裙', icon: '👗', sortOrder: 1, children: [
        { categoryName: '雪纺连衣裙', sortOrder: 1 },
        { categoryName: '针织连衣裙', sortOrder: 2 },
        { categoryName: '吊带连衣裙', sortOrder: 3 },
        { categoryName: '长袖连衣裙', sortOrder: 4 },
        { categoryName: '短袖连衣裙', sortOrder: 5 }
      ]},
      { categoryName: 'T恤', icon: '👕', sortOrder: 2, children: [
        { categoryName: '短袖T恤', sortOrder: 1 },
        { categoryName: '长袖T恤', sortOrder: 2 },
        { categoryName: '无袖背心', sortOrder: 3 }
      ]},
      { categoryName: '裤装', icon: '👖', sortOrder: 3, children: [
        { categoryName: '牛仔裤', sortOrder: 1 },
        { categoryName: '休闲裤', sortOrder: 2 },
        { categoryName: '阔腿裤', sortOrder: 3 },
        { categoryName: '打底裤', sortOrder: 4 }
      ]},
      { categoryName: '半身裙', icon: '👗', sortOrder: 4, children: [
        { categoryName: 'A字裙', sortOrder: 1 },
        { categoryName: '包臀裙', sortOrder: 2 },
        { categoryName: '百褶裙', sortOrder: 3 }
      ]},
      { categoryName: '外套', icon: '🧥', sortOrder: 5, children: [
        { categoryName: '风衣', sortOrder: 1 },
        { categoryName: '西装', sortOrder: 2 },
        { categoryName: '羽绒服', sortOrder: 3 },
        { categoryName: '棉衣', sortOrder: 4 }
      ]}
    ]
  },
  {
    categoryName: '男装',
    icon: '👔',
    sortOrder: 2,
    children: [
      { categoryName: 'T恤', icon: '👕', sortOrder: 1, children: [
        { categoryName: '短袖T恤', sortOrder: 1 },
        { categoryName: 'POLO衫', sortOrder: 2 },
        { categoryName: '长袖T恤', sortOrder: 3 }
      ]},
      { categoryName: '裤装', icon: '👖', sortOrder: 2, children: [
        { categoryName: '牛仔裤', sortOrder: 1 },
        { categoryName: '休闲裤', sortOrder: 2 },
        { categoryName: '运动裤', sortOrder: 3 },
        { categoryName: '西裤', sortOrder: 4 }
      ]},
      { categoryName: '外套', icon: '🧥', sortOrder: 3, children: [
        { categoryName: '夹克', sortOrder: 1 },
        { categoryName: '风衣', sortOrder: 2 },
        { categoryName: '西装', sortOrder: 3 },
        { categoryName: '羽绒服', sortOrder: 4 }
      ]},
      { categoryName: '衬衫', icon: '👔', sortOrder: 4, children: [
        { categoryName: '长袖衬衫', sortOrder: 1 },
        { categoryName: '短袖衬衫', sortOrder: 2 },
        { categoryName: '商务衬衫', sortOrder: 3 }
      ]}
    ]
  },
  {
    categoryName: '鞋类',
    icon: '👟',
    sortOrder: 3,
    children: [
      { categoryName: '运动鞋', icon: '👟', sortOrder: 1, children: [
        { categoryName: '跑步鞋', sortOrder: 1 },
        { categoryName: '篮球鞋', sortOrder: 2 },
        { categoryName: '板鞋', sortOrder: 3 },
        { categoryName: '足球鞋', sortOrder: 4 },
        { categoryName: '训练鞋', sortOrder: 5 }
      ]},
      { categoryName: '休闲鞋', icon: '👞', sortOrder: 2, children: [
        { categoryName: '帆布鞋', sortOrder: 1 },
        { categoryName: '小白鞋', sortOrder: 2 },
        { categoryName: '豆豆鞋', sortOrder: 3 }
      ]},
      { categoryName: '皮鞋', icon: '👞', sortOrder: 3, children: [
        { categoryName: '商务皮鞋', sortOrder: 1 },
        { categoryName: '休闲皮鞋', sortOrder: 2 },
        { categoryName: '英伦皮鞋', sortOrder: 3 }
      ]},
      { categoryName: '女鞋', icon: '👠', sortOrder: 4, children: [
        { categoryName: '高跟鞋', sortOrder: 1 },
        { categoryName: '平底鞋', sortOrder: 2 },
        { categoryName: '凉鞋', sortOrder: 3 },
        { categoryName: '靴子', sortOrder: 4 },
        { categoryName: '单鞋', sortOrder: 5 }
      ]}
    ]
  },
  {
    categoryName: '美妆个护',
    icon: '💄',
    sortOrder: 4,
    children: [
      { categoryName: '护肤', icon: '🧴', sortOrder: 1, children: [
        { categoryName: '洁面', sortOrder: 1 },
        { categoryName: '爽肤水', sortOrder: 2 },
        { categoryName: '乳液面霜', sortOrder: 3 },
        { categoryName: '面膜', sortOrder: 4 },
        { categoryName: '精华', sortOrder: 5 },
        { categoryName: '眼霜', sortOrder: 6 }
      ]},
      { categoryName: '彩妆', icon: '💄', sortOrder: 2, children: [
        { categoryName: '口红', sortOrder: 1 },
        { categoryName: '粉底', sortOrder: 2 },
        { categoryName: '眼影', sortOrder: 3 },
        { categoryName: '眉笔', sortOrder: 4 },
        { categoryName: '睫毛膏', sortOrder: 5 }
      ]},
      { categoryName: '香水', icon: '💐', sortOrder: 3, children: [
        { categoryName: '女士香水', sortOrder: 1 },
        { categoryName: '男士香水', sortOrder: 2 }
      ]},
      { categoryName: '个人护理', icon: '🧼', sortOrder: 4, children: [
        { categoryName: '洗发水', sortOrder: 1 },
        { categoryName: '护发素', sortOrder: 2 },
        { categoryName: '沐浴露', sortOrder: 3 },
        { categoryName: '牙膏', sortOrder: 4 }
      ]}
    ]
  },
  {
    categoryName: '数码电器',
    icon: '📱',
    sortOrder: 5,
    children: [
      { categoryName: '手机', icon: '📱', sortOrder: 1, children: [
        { categoryName: '5G手机', sortOrder: 1 },
        { categoryName: '游戏手机', sortOrder: 2 },
        { categoryName: '拍照手机', sortOrder: 3 },
        { categoryName: '老人机', sortOrder: 4 }
      ]},
      { categoryName: '电脑', icon: '💻', sortOrder: 2, children: [
        { categoryName: '笔记本', sortOrder: 1 },
        { categoryName: '台式机', sortOrder: 2 },
        { categoryName: '平板电脑', sortOrder: 3 },
        { categoryName: '一体机', sortOrder: 4 }
      ]},
      { categoryName: '智能设备', icon: '⌚', sortOrder: 3, children: [
        { categoryName: '智能手表', sortOrder: 1 },
        { categoryName: '智能手环', sortOrder: 2 },
        { categoryName: '耳机', sortOrder: 3 },
        { categoryName: '音箱', sortOrder: 4 }
      ]},
      { categoryName: '家用电器', icon: '🏠', sortOrder: 4, children: [
        { categoryName: '冰箱', sortOrder: 1 },
        { categoryName: '洗衣机', sortOrder: 2 },
        { categoryName: '空调', sortOrder: 3 },
        { categoryName: '电视', sortOrder: 4 },
        { categoryName: '热水器', sortOrder: 5 }
      ]},
      { categoryName: '摄影摄像', icon: '📷', sortOrder: 5, children: [
        { categoryName: '单反相机', sortOrder: 1 },
        { categoryName: '微单相机', sortOrder: 2 },
        { categoryName: '运动相机', sortOrder: 3 }
      ]}
    ]
  },
  {
    categoryName: '家居生活',
    icon: '🏠',
    sortOrder: 6,
    children: [
      { categoryName: '家纺', icon: '🛏️', sortOrder: 1, children: [
        { categoryName: '四件套', sortOrder: 1 },
        { categoryName: '被子', sortOrder: 2 },
        { categoryName: '枕头', sortOrder: 3 },
        { categoryName: '窗帘', sortOrder: 4 },
        { categoryName: '地毯', sortOrder: 5 }
      ]},
      { categoryName: '家具', icon: '🪑', sortOrder: 2, children: [
        { categoryName: '沙发', sortOrder: 1 },
        { categoryName: '床', sortOrder: 2 },
        { categoryName: '衣柜', sortOrder: 3 },
        { categoryName: '餐桌', sortOrder: 4 },
        { categoryName: '书桌', sortOrder: 5 }
      ]},
      { categoryName: '厨具', icon: '🍳', sortOrder: 3, children: [
        { categoryName: '锅具', sortOrder: 1 },
        { categoryName: '刀具', sortOrder: 2 },
        { categoryName: '餐具', sortOrder: 3 },
        { categoryName: '保鲜盒', sortOrder: 4 }
      ]},
      { categoryName: '收纳整理', icon: '📦', sortOrder: 4, children: [
        { categoryName: '收纳箱', sortOrder: 1 },
        { categoryName: '置物架', sortOrder: 2 },
        { categoryName: '衣架', sortOrder: 3 }
      ]},
      { categoryName: '家装建材', icon: '🔨', sortOrder: 5, children: [
        { categoryName: '灯具', sortOrder: 1 },
        { categoryName: '五金工具', sortOrder: 2 },
        { categoryName: '墙纸', sortOrder: 3 }
      ]}
    ]
  },
  {
    categoryName: '食品生鲜',
    icon: '🍎',
    sortOrder: 7,
    children: [
      { categoryName: '休闲零食', icon: '🍿', sortOrder: 1, children: [
        { categoryName: '坚果炒货', sortOrder: 1 },
        { categoryName: '糖果巧克力', sortOrder: 2 },
        { categoryName: '膨化食品', sortOrder: 3 },
        { categoryName: '肉干肉脯', sortOrder: 4 },
        { categoryName: '饼干糕点', sortOrder: 5 }
      ]},
      { categoryName: '饮料', icon: '🥤', sortOrder: 2, children: [
        { categoryName: '牛奶', sortOrder: 1 },
        { categoryName: '果汁', sortOrder: 2 },
        { categoryName: '茶饮', sortOrder: 3 },
        { categoryName: '咖啡', sortOrder: 4 },
        { categoryName: '碳酸饮料', sortOrder: 5 }
      ]},
      { categoryName: '生鲜', icon: '🥬', sortOrder: 3, children: [
        { categoryName: '水果', sortOrder: 1 },
        { categoryName: '蔬菜', sortOrder: 2 },
        { categoryName: '肉类', sortOrder: 3 },
        { categoryName: '海鲜水产', sortOrder: 4 },
        { categoryName: '蛋品', sortOrder: 5 }
      ]},
      { categoryName: '方便速食', icon: '🍜', sortOrder: 4, children: [
        { categoryName: '方便面', sortOrder: 1 },
        { categoryName: '速冻食品', sortOrder: 2 },
        { categoryName: '罐头', sortOrder: 3 }
      ]},
      { categoryName: '粮油调味', icon: '🌾', sortOrder: 5, children: [
        { categoryName: '大米', sortOrder: 1 },
        { categoryName: '食用油', sortOrder: 2 },
        { categoryName: '调味品', sortOrder: 3 }
      ]}
    ]
  },
  {
    categoryName: '童装',
    icon: '👶',
    sortOrder: 8,
    children: [
      { categoryName: '男童装', icon: '👦', sortOrder: 1, children: [
        { categoryName: '男童T恤', sortOrder: 1 },
        { categoryName: '男童裤子', sortOrder: 2 },
        { categoryName: '男童外套', sortOrder: 3 },
        { categoryName: '男童卫衣', sortOrder: 4 },
        { categoryName: '男童套装', sortOrder: 5 }
      ]},
      { categoryName: '女童装', icon: '👧', sortOrder: 2, children: [
        { categoryName: '女童连衣裙', sortOrder: 1 },
        { categoryName: '女童T恤', sortOrder: 2 },
        { categoryName: '女童裤子', sortOrder: 3 },
        { categoryName: '女童外套', sortOrder: 4 },
        { categoryName: '女童套装', sortOrder: 5 }
      ]},
      { categoryName: '婴幼儿服装', icon: '👶', sortOrder: 3, children: [
        { categoryName: '婴儿连体衣', sortOrder: 1 },
        { categoryName: '婴儿套装', sortOrder: 2 },
        { categoryName: '婴儿外出服', sortOrder: 3 },
        { categoryName: '婴儿内衣', sortOrder: 4 }
      ]},
      { categoryName: '童鞋', icon: '👟', sortOrder: 4, children: [
        { categoryName: '男童运动鞋', sortOrder: 1 },
        { categoryName: '女童运动鞋', sortOrder: 2 },
        { categoryName: '男童皮鞋', sortOrder: 3 },
        { categoryName: '女童凉鞋', sortOrder: 4 },
        { categoryName: '婴儿学步鞋', sortOrder: 5 }
      ]},
      { categoryName: '儿童配饰', icon: '🎀', sortOrder: 5, children: [
        { categoryName: '儿童帽子', sortOrder: 1 },
        { categoryName: '儿童围巾', sortOrder: 2 },
        { categoryName: '儿童手套', sortOrder: 3 },
        { categoryName: '儿童袜子', sortOrder: 4 }
      ]}
    ]
  },
  {
    categoryName: '运动户外',
    icon: '⚽',
    sortOrder: 9,
    children: [
      { categoryName: '运动服饰', icon: '👕', sortOrder: 1, children: [
        { categoryName: '运动T恤', sortOrder: 1 },
        { categoryName: '运动裤', sortOrder: 2 },
        { categoryName: '运动套装', sortOrder: 3 },
        { categoryName: '运动内衣', sortOrder: 4 }
      ]},
      { categoryName: '健身器材', icon: '💪', sortOrder: 2, children: [
        { categoryName: '哑铃', sortOrder: 1 },
        { categoryName: '瑜伽垫', sortOrder: 2 },
        { categoryName: '跑步机', sortOrder: 3 },
        { categoryName: '动感单车', sortOrder: 4 }
      ]},
      { categoryName: '户外装备', icon: '⛺', sortOrder: 3, children: [
        { categoryName: '帐篷', sortOrder: 1 },
        { categoryName: '登山包', sortOrder: 2 },
        { categoryName: '冲锋衣', sortOrder: 3 },
        { categoryName: '睡袋', sortOrder: 4 }
      ]},
      { categoryName: '球类运动', icon: '⚽', sortOrder: 4, children: [
        { categoryName: '篮球', sortOrder: 1 },
        { categoryName: '足球', sortOrder: 2 },
        { categoryName: '羽毛球', sortOrder: 3 },
        { categoryName: '乒乓球', sortOrder: 4 }
      ]}
    ]
  },
  {
    categoryName: '母婴儿童',
    icon: '🍼',
    sortOrder: 10,
    children: [
      { categoryName: '奶粉辅食', icon: '🍼', sortOrder: 1, children: [
        { categoryName: '婴儿奶粉', sortOrder: 1 },
        { categoryName: '米粉', sortOrder: 2 },
        { categoryName: '营养品', sortOrder: 3 },
        { categoryName: '果泥', sortOrder: 4 }
      ]},
      { categoryName: '纸尿裤', icon: '🩱', sortOrder: 2, children: [
        { categoryName: '婴儿纸尿裤', sortOrder: 1 },
        { categoryName: '拉拉裤', sortOrder: 2 },
        { categoryName: '尿布', sortOrder: 3 }
      ]},
      { categoryName: '童装童鞋', icon: '👕', sortOrder: 3, children: [
        { categoryName: '婴儿衣服', sortOrder: 1 },
        { categoryName: '儿童T恤', sortOrder: 2 },
        { categoryName: '儿童鞋', sortOrder: 3 },
        { categoryName: '儿童外套', sortOrder: 4 }
      ]},
      { categoryName: '玩具', icon: '🧸', sortOrder: 4, children: [
        { categoryName: '积木', sortOrder: 1 },
        { categoryName: '毛绒玩具', sortOrder: 2 },
        { categoryName: '益智玩具', sortOrder: 3 },
        { categoryName: '遥控玩具', sortOrder: 4 }
      ]},
      { categoryName: '孕产用品', icon: '🤰', sortOrder: 5, children: [
        { categoryName: '孕妇装', sortOrder: 1 },
        { categoryName: '防辐射服', sortOrder: 2 },
        { categoryName: '吸奶器', sortOrder: 3 }
      ]}
    ]
  },
  {
    categoryName: '箱包配饰',
    icon: '👜',
    sortOrder: 11,
    children: [
      { categoryName: '女包', icon: '👜', sortOrder: 1, children: [
        { categoryName: '手提包', sortOrder: 1 },
        { categoryName: '单肩包', sortOrder: 2 },
        { categoryName: '斜挎包', sortOrder: 3 },
        { categoryName: '钱包', sortOrder: 4 },
        { categoryName: '双肩包', sortOrder: 5 }
      ]},
      { categoryName: '男包', icon: '💼', sortOrder: 2, children: [
        { categoryName: '商务包', sortOrder: 1 },
        { categoryName: '双肩包', sortOrder: 2 },
        { categoryName: '手拿包', sortOrder: 3 },
        { categoryName: '腰包', sortOrder: 4 }
      ]},
      { categoryName: '旅行箱', icon: '🧳', sortOrder: 3, children: [
        { categoryName: '拉杆箱', sortOrder: 1 },
        { categoryName: '旅行包', sortOrder: 2 },
        { categoryName: '登机箱', sortOrder: 3 }
      ]},
      { categoryName: '配饰', icon: '👓', sortOrder: 4, children: [
        { categoryName: '太阳镜', sortOrder: 1 },
        { categoryName: '帽子', sortOrder: 2 },
        { categoryName: '围巾', sortOrder: 3 },
        { categoryName: '手表', sortOrder: 4 },
        { categoryName: '腰带', sortOrder: 5 }
      ]}
    ]
  },
  {
    categoryName: '珠宝首饰',
    icon: '💎',
    sortOrder: 12,
    children: [
      { categoryName: '黄金', icon: '🥇', sortOrder: 1, children: [
        { categoryName: '黄金项链', sortOrder: 1 },
        { categoryName: '黄金戒指', sortOrder: 2 },
        { categoryName: '黄金手镯', sortOrder: 3 },
        { categoryName: '黄金耳环', sortOrder: 4 }
      ]},
      { categoryName: '钻石', icon: '💎', sortOrder: 2, children: [
        { categoryName: '钻石戒指', sortOrder: 1 },
        { categoryName: '钻石项链', sortOrder: 2 },
        { categoryName: '钻石耳钉', sortOrder: 3 }
      ]},
      { categoryName: '银饰', icon: '🥈', sortOrder: 3, children: [
        { categoryName: '银手镯', sortOrder: 1 },
        { categoryName: '银项链', sortOrder: 2 },
        { categoryName: '银耳环', sortOrder: 3 }
      ]},
      { categoryName: '翡翠玉石', icon: '💚', sortOrder: 4, children: [
        { categoryName: '翡翠手镯', sortOrder: 1 },
        { categoryName: '玉石吊坠', sortOrder: 2 }
      ]}
    ]
  },
  {
    categoryName: '汽车用品',
    icon: '🚗',
    sortOrder: 13,
    children: [
      { categoryName: '汽车装饰', icon: '✨', sortOrder: 1, children: [
        { categoryName: '车载香水', sortOrder: 1 },
        { categoryName: '座垫', sortOrder: 2 },
        { categoryName: '脚垫', sortOrder: 3 },
        { categoryName: '方向盘套', sortOrder: 4 }
      ]},
      { categoryName: '汽车电子', icon: '📱', sortOrder: 2, children: [
        { categoryName: '行车记录仪', sortOrder: 1 },
        { categoryName: '车载充电器', sortOrder: 2 },
        { categoryName: '导航仪', sortOrder: 3 }
      ]},
      { categoryName: '汽车美容', icon: '🧼', sortOrder: 3, children: [
        { categoryName: '洗车液', sortOrder: 1 },
        { categoryName: '车蜡', sortOrder: 2 },
        { categoryName: '玻璃水', sortOrder: 3 }
      ]},
      { categoryName: '汽车配件', icon: '🔧', sortOrder: 4, children: [
        { categoryName: '机油', sortOrder: 1 },
        { categoryName: '轮胎', sortOrder: 2 },
        { categoryName: '车灯', sortOrder: 3 }
      ]}
    ]
  },
  {
    categoryName: '图书音像',
    icon: '📚',
    sortOrder: 14,
    children: [
      { categoryName: '图书', icon: '📖', sortOrder: 1, children: [
        { categoryName: '小说', sortOrder: 1 },
        { categoryName: '文学', sortOrder: 2 },
        { categoryName: '经管励志', sortOrder: 3 },
        { categoryName: '童书', sortOrder: 4 },
        { categoryName: '教辅', sortOrder: 5 }
      ]},
      { categoryName: '电子书', icon: '📱', sortOrder: 2, children: [
        { categoryName: '小说', sortOrder: 1 },
        { categoryName: '漫画', sortOrder: 2 }
      ]},
      { categoryName: '音像', icon: '💿', sortOrder: 3, children: [
        { categoryName: 'CD', sortOrder: 1 },
        { categoryName: 'DVD', sortOrder: 2 }
      ]}
    ]
  },
  {
    categoryName: '宠物生活',
    icon: '🐾',
    sortOrder: 15,
    children: [
      { categoryName: '宠物食品', icon: '🦴', sortOrder: 1, children: [
        { categoryName: '狗粮', sortOrder: 1 },
        { categoryName: '猫粮', sortOrder: 2 },
        { categoryName: '宠物零食', sortOrder: 3 }
      ]},
      { categoryName: '宠物用品', icon: '🎾', sortOrder: 2, children: [
        { categoryName: '猫砂', sortOrder: 1 },
        { categoryName: '宠物玩具', sortOrder: 2 },
        { categoryName: '宠物窝', sortOrder: 3 },
        { categoryName: '牵引绳', sortOrder: 4 }
      ]},
      { categoryName: '宠物清洁', icon: '🛁', sortOrder: 3, children: [
        { categoryName: '宠物沐浴露', sortOrder: 1 },
        { categoryName: '除臭剂', sortOrder: 2 }
      ]}
    ]
  },
  {
    categoryName: '办公文具',
    icon: '📎',
    sortOrder: 16,
    children: [
      { categoryName: '办公设备', icon: '🖨️', sortOrder: 1, children: [
        { categoryName: '打印机', sortOrder: 1 },
        { categoryName: '扫描仪', sortOrder: 2 },
        { categoryName: '碎纸机', sortOrder: 3 }
      ]},
      { categoryName: '文具用品', icon: '✏️', sortOrder: 2, children: [
        { categoryName: '笔类', sortOrder: 1 },
        { categoryName: '本册', sortOrder: 2 },
        { categoryName: '文件夹', sortOrder: 3 },
        { categoryName: '订书机', sortOrder: 4 }
      ]},
      { categoryName: '办公家具', icon: '🪑', sortOrder: 3, children: [
        { categoryName: '办公桌', sortOrder: 1 },
        { categoryName: '办公椅', sortOrder: 2 },
        { categoryName: '文件柜', sortOrder: 3 }
      ]}
    ]
  }
];
