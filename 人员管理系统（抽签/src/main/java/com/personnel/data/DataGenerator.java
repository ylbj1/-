package com.personnel.data;

import com.personnel.entity.Category;
import com.personnel.entity.Person;
import com.personnel.entity.User;
import com.personnel.repository.CategoryRepository;
import com.personnel.repository.PersonRepository;
import com.personnel.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
public class DataGenerator implements CommandLineRunner {

    private final PersonRepository personRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final Random random = new Random();

    public DataGenerator(PersonRepository personRepository, UserRepository userRepository, CategoryRepository categoryRepository) {
        this.personRepository = personRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // 只在数据库中没有数据时生成
        if (personRepository.count() > 0) {
            return;
        }

        // 获取管理员用户
        User admin = userRepository.findByUsername("admin");
        if (admin == null) {
            return;
        }
        
        // 获取所有可用的专业类别
        List<Category> categories = categoryRepository.findByIsActiveTrueOrderBySortAsc();
        if (categories.isEmpty()) {
            // 如果没有类别，先创建一些默认类别
            List<Category> defaultCategories = new ArrayList<>();
            String[] categoryNames = {"技术类", "管理类", "市场类", "销售类", "财务类", "人力资源类", "行政类", "客服类"};
            
            for (int i = 0; i < categoryNames.length; i++) {
                Category category = new Category();
                category.setName(categoryNames[i]);
                category.setDescription(categoryNames[i] + "部门");
                category.setSort(i + 1);
                defaultCategories.add(category);
            }
            
            categories = categoryRepository.saveAll(defaultCategories);
        }

        // 常用姓名
        String[] surnames = "张王李赵刘陈杨黄周吴徐孙胡朱高林何郭马罗梁宋郑谢韩唐冯于董萧程曹袁邓许傅沈曾彭吕苏卢蒋蔡贾丁魏薛叶阎余潘杜戴夏钟汪田任姜范方石姚谭廖邹熊金陆郝孔白崔康毛邱秦江史顾侯邵孟龙万段雷钱汤尹黎易常武乔贺赖龚文".split("");
        String[] names = "伟芳秀英娜敏静丽强磊军洋勇艳杰涛磊超秀敏静丽强磊军洋勇艳杰涛磊超".split("");

        // 常用职位
        String[] positions = "总裁,副总裁,总经理,副总经理,部门经理,主管,专员,助理,工程师,高级工程师,技术员,分析师,设计师,程序员,测试员,产品经理,项目经理,销售经理,销售专员,市场经理,市场专员,财务经理,会计,出纳,人力资源经理,HR专员,行政经理,行政专员,客服经理,客服专员,运维工程师,网络工程师,数据库管理员,架构师,研发总监,技术总监,质量经理,质量专员,采购经理,采购专员,物流经理,物流专员,生产经理,生产专员,仓库管理员,司机,保安,保洁,厨师,前台,接待员,讲师,教授,研究员,医生,护士,律师,顾问,编辑,记者,摄影师,设计师,艺术家,运动员".split(",");

        // 常用部门
        String[] departments = "董事会,总裁办,总经理办公室,行政部,人力资源部,财务部,市场部,销售部,研发部,技术部,产品部,设计部,测试部,运维部,生产部,质量部,采购部,物流部,仓储部,客服部,法务部,公关部,培训部,市场调研部,战略规划部,投资部,审计部,信息部,安全部,环境部,工会,团委,党委,纪检部,监察室,离退休人员管理部".split(",");

        // 常用职称
        String[] titles = "教授,副教授,讲师,助教,研究员,副研究员,助理研究员,工程师,高级工程师,助理工程师,技术员,高级技师,技师,高级工,中级工,初级工,主任医师,副主任医师,主治医师,医师,助理医师,护师,护士,主管护师,副主任护师,主任护师,会计师,高级会计师,助理会计师,审计师,高级审计师,经济师,高级经济师,助理经济师,统计师,高级统计师,翻译,高级翻译,编辑,高级编辑,记者,高级记者,律师,高级律师,顾问,高级顾问,设计师,高级设计师,架构师,高级架构师,产品经理,高级产品经理,项目经理,高级项目经理,销售经理,高级销售经理,市场经理,高级市场经理,人力资源经理,高级人力资源经理,财务经理,高级财务经理,行政经理,高级行政经理".split(",");

        // 专业方向
        String[] specialties = "人工智能,软件工程,大数据,云计算,网络安全,嵌入式系统,区块链,物联网,计算机视觉,自然语言处理,电子设计,通信工程,集成电路,自动化,光电工程,信号处理,电磁兼容,微电子,电力电子,机械设计,制造工程,机器人,车辆工程,航空航天,船舶工程,材料工程,能源工程,生物医学工程,临床医学,基础医学,预防医学,口腔医学,药学,护理学,中医学,针灸推拿,康复医学,医学影像,企业管理,市场营销,人力资源管理,财务管理,战略管理,运营管理,项目管理,供应链管理,质量管理,行政管理,宏观经济学,微观经济学,国际经济,金融,财政学,统计学,计量经济学,产业经济,区域经济,劳动经济,教育学原理,课程与教学论,教育史,比较教育学,学前教育,高等教育,职业技术教育,特殊教育,教育技术学,教育管理,中国语言文学,外国语言文学,新闻传播学,艺术学,历史学,哲学,社会学,心理学,政治学,法学".split(",");

        // 学历
        String[] educations = "博士,硕士,本科,大专,中专".split(",");

        // 学位
        String[] degrees = "博士,硕士,学士,无".split(",");

        // 状态
        String[] statuses = "在位,退休,调离".split(",");

        // 城市
        String[] cities = "北京市,上海市,广州市,深圳市,杭州市,南京市,成都市,武汉市,重庆市,天津市,苏州市,西安市,长沙市,沈阳市,青岛市,郑州市,大连市,东莞市,宁波市,厦门市".split(",");

        List<Person> persons = new ArrayList<>();

        for (int i = 0; i < 200; i++) {
            Person person = new Person();
            
            // 生成姓名
            String surname = surnames[random.nextInt(surnames.length)];
            String name = names[random.nextInt(names.length)];
            person.setName(surname + name);
            
            // 性别
            person.setGender(random.nextBoolean() ? "男" : "女");
            
            // 年龄
            person.setAge(22 + random.nextInt(39));
            
            // 职位
            person.setPosition(positions[random.nextInt(positions.length)]);
            
            // 部门
            person.setDepartment(departments[random.nextInt(departments.length)]);
            
            // 职称
            person.setTitle(titles[random.nextInt(titles.length)]);
            
            // 专业类目
            Category randomCategory = categories.get(random.nextInt(categories.size()));
            person.setCategory(randomCategory);
            
            // 专业方向
            person.setSpecialty(specialties[random.nextInt(specialties.length)]);
            
            // 学历
            String education = educations[random.nextInt(educations.length)];
            person.setEducation(education);
            
            // 学位
            if (education.equals("博士")) {
                person.setDegree("博士");
            } else if (education.equals("硕士")) {
                person.setDegree("硕士");
            } else if (education.equals("本科")) {
                person.setDegree("学士");
            } else {
                person.setDegree("无");
            }
            
            // 手机号
            person.setPhone("1" + (random.nextInt(900000000) + 1000000000));
            
            // 邮箱
            person.setEmail(person.getName().toLowerCase() + "_" + i + "@example.com");
            
            // 身份证号
            person.setIdCard(generateIdCard());
            
            // 地址
            person.setAddress(cities[random.nextInt(cities.length)] + "市" + 
                    (random.nextInt(10) + 1) + "区" + 
                    (random.nextInt(100) + 1) + "号");
            
            // 状态
            double statusProb = random.nextDouble();
            if (statusProb < 0.1) {
                person.setStatus("退休");
            } else if (statusProb < 0.2) {
                person.setStatus("调离");
            } else {
                person.setStatus("在位");
            }
            
            // 创建人
            person.setCreateBy(admin);
            
            persons.add(person);
        }

        // 批量保存
        personRepository.saveAll(persons);
        System.out.println("成功生成200条人员数据！");
    }

    private String generateIdCard() {
        // 简化版身份证号生成
        StringBuilder sb = new StringBuilder();
        // 6位地区码
        sb.append(String.format("%06d", random.nextInt(1000000)));
        // 4位出生年份
        sb.append(String.format("%04d", 1960 + random.nextInt(60)));
        // 2位出生月份
        sb.append(String.format("%02d", 1 + random.nextInt(12)));
        // 2位出生日期
        sb.append(String.format("%02d", 1 + random.nextInt(28)));
        // 3位顺序码
        sb.append(String.format("%03d", random.nextInt(1000)));
        // 1位校验码
        sb.append(random.nextInt(10));
        return sb.toString();
    }
}
