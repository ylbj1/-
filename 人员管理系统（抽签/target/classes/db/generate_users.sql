-- 生成200个用户数据的SQL脚本
-- 执行前请确保sys_category和sys_user表已存在
-- 专业类目ID 1-8对应：计算机科学、电子工程、机械工程、医学、管理学、经济学、教育学、文学

DELIMITER $$
DROP PROCEDURE IF EXISTS generate_person_data $$
CREATE PROCEDURE generate_person_data()
BEGIN
    DECLARE i INT DEFAULT 1;
    DECLARE v_name VARCHAR(50);
    DECLARE v_gender VARCHAR(10);
    DECLARE v_age INT;
    DECLARE v_title VARCHAR(50);
    DECLARE v_position VARCHAR(50);
    DECLARE v_department VARCHAR(50);
    DECLARE v_category_id INT;
    DECLARE v_specialty VARCHAR(100);
    DECLARE v_education VARCHAR(50);
    DECLARE v_degree VARCHAR(50);
    DECLARE v_phone VARCHAR(20);
    DECLARE v_email VARCHAR(100);
    DECLARE v_id_card VARCHAR(20);
    DECLARE v_address VARCHAR(255);
    DECLARE v_status VARCHAR(20);
    
    -- 常用姓名列表（中文姓氏+名字组合）
    DECLARE names VARCHAR(500) DEFAULT '张王李赵刘陈杨黄周吴徐孙胡朱高林何郭马罗梁宋郑谢韩唐冯于董萧程曹袁邓许傅沈曾彭吕苏卢蒋蔡贾丁魏薛叶阎余潘杜戴夏钟汪田任姜范方石姚谭廖邹熊金陆郝孔白崔康毛邱秦江史顾侯邵孟龙万段雷钱汤尹黎易常武乔贺赖龚文';
    
    -- 常用职位列表
    DECLARE positions VARCHAR(500) DEFAULT '总裁,副总裁,总经理,副总经理,部门经理,主管,专员,助理,工程师,高级工程师,技术员,分析师,设计师,程序员,测试员,产品经理,项目经理,销售经理,销售专员,市场经理,市场专员,财务经理,会计,出纳,人力资源经理,HR专员,行政经理,行政专员,客服经理,客服专员,运维工程师,网络工程师,数据库管理员,架构师,研发总监,技术总监,质量经理,质量专员,采购经理,采购专员,物流经理,物流专员,生产经理,生产专员,仓库管理员,司机,保安,保洁,厨师,前台,接待员,讲师,教授,研究员,医生,护士,律师,顾问,编辑,记者,摄影师,设计师,艺术家,运动员';
    
    -- 常用部门列表
    DECLARE departments VARCHAR(500) DEFAULT '董事会,总裁办,总经理办公室,行政部,人力资源部,财务部,市场部,销售部,研发部,技术部,产品部,设计部,测试部,运维部,生产部,质量部,采购部,物流部,仓储部,客服部,法务部,公关部,培训部,市场调研部,战略规划部,投资部,审计部,信息部,安全部,环境部,工会,团委,党委,纪检部,监察室,离退休人员管理部';
    
    -- 常用职称列表
    DECLARE titles VARCHAR(500) DEFAULT '教授,副教授,讲师,助教,研究员,副研究员,助理研究员,工程师,高级工程师,助理工程师,技术员,高级技师,技师,高级工,中级工,初级工,主任医师,副主任医师,主治医师,医师,助理医师,护师,护士,主管护师,副主任护师,主任护师,会计师,高级会计师,助理会计师,审计师,高级审计师,经济师,高级经济师,助理经济师,统计师,高级统计师,翻译,高级翻译,编辑,高级编辑,记者,高级记者,律师,高级律师,顾问,高级顾问,设计师,高级设计师,架构师,高级架构师,产品经理,高级产品经理,项目经理,高级项目经理,销售经理,高级销售经理,市场经理,高级市场经理,人力资源经理,高级人力资源经理,财务经理,高级财务经理,行政经理,高级行政经理';
    
    -- 专业方向列表（对应8个专业类目）
    DECLARE specialties VARCHAR(1000) DEFAULT 
        '计算机科学:人工智能,软件工程,大数据,云计算,网络安全,嵌入式系统,区块链,物联网,计算机视觉,自然语言处理;' ||
        '电子工程:电子设计,通信工程,集成电路,自动化,嵌入式系统,光电工程,信号处理,电磁兼容,微电子,电力电子;' ||
        '机械工程:机械设计,制造工程,自动化,机器人,车辆工程,航空航天,船舶工程,材料工程,能源工程,生物医学工程;' ||
        '医学:临床医学,基础医学,预防医学,口腔医学,药学,护理学,中医学,针灸推拿,康复医学,医学影像;' ||
        '管理学:企业管理,市场营销,人力资源管理,财务管理,战略管理,运营管理,项目管理,供应链管理,质量管理,行政管理;' ||
        '经济学:宏观经济学,微观经济学,国际经济,金融,财政学,统计学,计量经济学,产业经济,区域经济,劳动经济;' ||
        '教育学:教育学原理,课程与教学论,教育史,比较教育学,学前教育,高等教育,职业技术教育,特殊教育,教育技术学,教育管理;' ||
        '文学:中国语言文学,外国语言文学,新闻传播学,艺术学,历史学,哲学,社会学,心理学,政治学,法学';
    
    -- 学历列表
    DECLARE educations VARCHAR(200) DEFAULT '博士,硕士,本科,大专,中专,高中,初中,小学';
    
    -- 学位列表
    DECLARE degrees VARCHAR(200) DEFAULT '博士,硕士,学士,无';
    
    -- 地址前缀列表
    DECLARE addresses VARCHAR(500) DEFAULT '北京市,上海市,广州市,深圳市,杭州市,南京市,成都市,武汉市,重庆市,天津市,苏州市,西安市,长沙市,沈阳市,青岛市,郑州市,大连市,东莞市,宁波市,厦门市,福州市,无锡市,昆明市,哈尔滨市,济南市,长春市,温州市,石家庄市,南宁市,常州市,泉州市,南昌市,贵阳市,太原市,烟台市,南通市,金华市,珠海市,惠州市,徐州市,海口市,乌鲁木齐市,兰州市,汕头市,潍坊市,洛阳市,唐山市,临沂市,邯郸市,台州市,扬州市,盐城市,保定市,镇江市,泰州市,济宁市,湖州市,嘉兴市,宜昌市,赣州市,淮安市,连云港市,淄博市,泸州市,玉溪市,芜湖市,德州市,邢台市,鄂尔多斯市,南宁市,沧州市,开封市,南阳市,岳阳市,湛江市,包头市,鞍山市,九江市,大庆市,安阳市,宿迁市,遵义市,衡阳市,上饶市,柳州市';
    
    -- 开始生成数据
    WHILE i <= 200 DO
        -- 生成随机姓名
        SET v_name = CONCAT(SUBSTRING(names, FLOOR(1 + (LENGTH(names) - 1) * RAND()) * 2 - 1, 2), 
                          SUBSTRING(names, FLOOR(1 + (LENGTH(names) - 1) * RAND()) * 2 - 1, 2));
        
        -- 生成随机性别
        SET v_gender = IF(RAND() > 0.5, '男', '女');
        
        -- 生成随机年龄（22-60岁）
        SET v_age = FLOOR(22 + RAND() * 39);
        
        -- 随机选择职位
        SET v_position = SUBSTRING_INDEX(SUBSTRING_INDEX(positions, ',', FLOOR(1 + RAND() * (LENGTH(positions) - LENGTH(REPLACE(positions, ',', '')))) + 1), ',', -1);
        
        -- 随机选择部门
        SET v_department = SUBSTRING_INDEX(SUBSTRING_INDEX(departments, ',', FLOOR(1 + RAND() * (LENGTH(departments) - LENGTH(REPLACE(departments, ',', '')))) + 1), ',', -1);
        
        -- 随机选择职称
        SET v_title = SUBSTRING_INDEX(SUBSTRING_INDEX(titles, ',', FLOOR(1 + RAND() * (LENGTH(titles) - LENGTH(REPLACE(titles, ',', '')))) + 1), ',', -1);
        
        -- 随机选择专业类目（1-8）
        SET v_category_id = FLOOR(1 + RAND() * 8);
        
        -- 根据专业类目选择对应的专业方向
        SET v_specialty = CASE v_category_id
            WHEN 1 THEN SUBSTRING_INDEX(SUBSTRING_INDEX(SUBSTRING_INDEX(specialties, '计算机科学:', -1), ';', 1), ',', FLOOR(1 + RAND() * 9) + 1)
            WHEN 2 THEN SUBSTRING_INDEX(SUBSTRING_INDEX(SUBSTRING_INDEX(specialties, '电子工程:', -1), ';', 1), ',', FLOOR(1 + RAND() * 9) + 1)
            WHEN 3 THEN SUBSTRING_INDEX(SUBSTRING_INDEX(SUBSTRING_INDEX(specialties, '机械工程:', -1), ';', 1), ',', FLOOR(1 + RAND() * 9) + 1)
            WHEN 4 THEN SUBSTRING_INDEX(SUBSTRING_INDEX(SUBSTRING_INDEX(specialties, '医学:', -1), ';', 1), ',', FLOOR(1 + RAND() * 9) + 1)
            WHEN 5 THEN SUBSTRING_INDEX(SUBSTRING_INDEX(SUBSTRING_INDEX(specialties, '管理学:', -1), ';', 1), ',', FLOOR(1 + RAND() * 9) + 1)
            WHEN 6 THEN SUBSTRING_INDEX(SUBSTRING_INDEX(SUBSTRING_INDEX(specialties, '经济学:', -1), ';', 1), ',', FLOOR(1 + RAND() * 9) + 1)
            WHEN 7 THEN SUBSTRING_INDEX(SUBSTRING_INDEX(SUBSTRING_INDEX(specialties, '教育学:', -1), ';', 1), ',', FLOOR(1 + RAND() * 9) + 1)
            WHEN 8 THEN SUBSTRING_INDEX(SUBSTRING_INDEX(SUBSTRING_INDEX(specialties, '文学:', -1), ';', 1), ',', FLOOR(1 + RAND() * 9) + 1)
        END;
        
        -- 随机选择学历
        SET v_education = SUBSTRING_INDEX(SUBSTRING_INDEX(educations, ',', FLOOR(1 + RAND() * (LENGTH(educations) - LENGTH(REPLACE(educations, ',', '')))) + 1), ',', -1);
        
        -- 根据学历选择学位
        SET v_degree = CASE 
            WHEN v_education = '博士' THEN '博士'
            WHEN v_education = '硕士' THEN '硕士'
            WHEN v_education = '本科' THEN '学士'
            ELSE '无'
        END;
        
        -- 生成随机手机号（13/15/17/18/19开头）
        SET v_phone = CONCAT(
            ELT(FLOOR(1 + RAND() * 5), '13', '15', '17', '18', '19'),
            LPAD(FLOOR(RAND() * 1000000000), 9, '0')
        );
        
        -- 生成随机邮箱
        SET v_email = CONCAT(
            LOWER(REPLACE(v_name, ' ', '')), 
            '_', 
            LPAD(FLOOR(RAND() * 10000), 4, '0'), 
            '@', 
            ELT(FLOOR(1 + RAND() * 5), 'example.com', 'gmail.com', 'qq.com', '163.com', '126.com')
        );
        
        -- 生成随机身份证号（简化版，实际需符合校验规则）
        SET v_id_card = CONCAT(
            LPAD(FLOOR(RAND() * 1000000), 6, '0'), -- 6位地区码
            LPAD(FLOOR(1960 + RAND() * 60), 4, '0'), -- 4位出生年份
            LPAD(FLOOR(1 + RAND() * 12), 2, '0'), -- 2位出生月份
            LPAD(FLOOR(1 + RAND() * 28), 2, '0'), -- 2位出生日期
            LPAD(FLOOR(RAND() * 1000), 3, '0'), -- 3位顺序码
            LPAD(FLOOR(RAND() * 10), 1, '0') -- 1位校验码
        );
        
        -- 生成随机地址
        SET v_address = CONCAT(
            SUBSTRING_INDEX(SUBSTRING_INDEX(addresses, ',', FLOOR(1 + RAND() * (LENGTH(addresses) - LENGTH(REPLACE(addresses, ',', '')))) + 1), ',', -1),
            '市',
            ELT(FLOOR(1 + RAND() * 10), '朝阳', '海淀', '西城', '东城', '丰台', '大兴', '通州', '昌平', '顺义', '房山'),
            '区',
            ELT(FLOOR(1 + RAND() * 20), '建国', '解放', '胜利', '和平', '幸福', '友谊', '人民', '民主', '团结', '前进', '光明', '希望', '未来', '发展', '创新', '和谐', '文明', '富强', '民主', '自由'),
            '路',
            LPAD(FLOOR(1 + RAND() * 100), 2, '0'),
            '号',
            '第',
            LPAD(FLOOR(1 + RAND() * 30), 2, '0'),
            '号楼',
            LPAD(FLOOR(1 + RAND() * 20), 2, '0'),
            '单元',
            LPAD(FLOOR(1 + RAND() * 30), 2, '0'),
            '室'
        );
        
        -- 随机选择状态（主要是在位，少量退休/调离）
        SET v_status = CASE 
            WHEN RAND() < 0.1 THEN '退休'
            WHEN RAND() < 0.2 THEN '调离'
            ELSE '在位'
        END;
        
        -- 插入数据到person_info表
        INSERT INTO person_info (
            name, gender, age, title, position, department, category_id, specialty, 
            education, degree, phone, email, id_card, address, status, is_active, create_by
        ) VALUES (
            v_name, v_gender, v_age, v_title, v_position, v_department, v_category_id, v_specialty, 
            v_education, v_degree, v_phone, v_email, v_id_card, v_address, v_status, 1, 1
        );
        
        SET i = i + 1;
    END WHILE;
END $$
DELIMITER ;

-- 执行存储过程生成数据
CALL generate_person_data();

-- 删除存储过程
DROP PROCEDURE IF EXISTS generate_person_data;

-- 显示生成的数据数量
SELECT COUNT(*) AS total_persons FROM person_info;