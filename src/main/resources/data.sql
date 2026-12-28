-- 插入测试用户
INSERT INTO users (username, email, password, avatar, role, is_online, created_at) VALUES
                                                                                       ('猫咪小管家', 'cat_manager@example.com', '$2b$10$oH/RmwegNbgGp9qYJ7.1seCDozKG.f05Ps22cqN54smBmfhE.rCa2', 'https://randomuser.me/api/portraits/women/32.jpg', 'USER', false, NOW()),
                                                                                       ('橘座铲屎官', 'orange_cat@example.com', '$2b$10$R.5FmMQJwU7B/W9bVXX4qOsoOSfyCBcxGG3A6jZbGqCYUou/7mZFe', 'https://randomuser.me/api/portraits/men/54.jpg', 'USER', false, NOW()),
                                                                                       ('喵星研究员', 'cat_researcher@example.com', '$2b$10$YpoBGQboX39yRKHl0thMG.1wzuHpHrP0hIpsWFONBXHVX/ZPcRxM.', 'https://randomuser.me/api/portraits/women/67.jpg', 'USER', false, NOW()),
                                                                                       ('布偶猫爱好者', 'ragdoll_lover@example.com', '$2b$10$fYv4asFoamjK5krWBKvQ0uzENWDAidI84pyIPMGqY7eYp1OpSOH5u', 'https://randomuser.me/api/portraits/women/45.jpg', 'USER', false, NOW()),
                                                                                       ('科学养猫人', 'scientific_cat@example.com', '$2b$10$6/PNMYSaal8sB2kuURF/K.IY0Af2Zc91IbUkmcrwgvB/MHWaLD4PW', 'https://randomuser.me/api/portraits/men/32.jpg', 'USER', false, NOW());

-- 插入测试帖子
INSERT INTO posts (title, content, user_id, category, tags, like_count, comment_count, view_count, is_top, is_essence, created_at) VALUES
                                                                                                                                       ('今天我家布偶猫学会了握手！', '训练了整整一个月，用她最喜欢的小鱼干做奖励，现在一伸手就乖乖把爪子放上来，太有成就感了！', 1, '布偶猫日常', '#布偶猫日常,#训练技巧', 128, 24, 356, false, true, '2024-06-01 10:30:00'),
                                                                                                                                       ('猫咪饮食计划分享', '分享一下我家猫咪的饮食计划，坚持了半年，猫咪的毛发变得超级柔顺，体重也控制得很好。主要原则：高蛋白、低碳水、定时定量。每天两顿主食罐+一顿干粮，每周两次自制猫饭。', 2, '健康养猫', '#健康养猫,#饮食计划,#猫饭', 89, 17, 215, true, false, '2024-06-01 14:20:00'),
                                                                                                                                       ('求助！猫咪凌晨4点叫醒我怎么办？', '我家猫咪最近总是凌晨4点叫我起床，已经持续一周了。试过晚上多陪玩消耗精力，睡前喂食，但效果不大。大家有什么好办法吗？', 3, '行为解读', '#行为解读,#求助,#叫早', 45, 32, 189, false, false, '2024-06-02 09:15:00'),
                                                                                                                                       ('暹罗猫打开了冰箱！', '我家暹罗猫今天居然自己打开了冰箱门，偷走了一条小鱼！现在正在教育它不能随便开冰箱，但看着它无辜的眼神又心软了...', 4, '猫咪日常', '#猫咪日常,#暹罗猫,#搞笑', 76, 15, 123, false, false, '2024-06-02 16:45:00'),
                                                                                                                                       ('猫咪年度体检项目清单', '刚带猫咪做完年度体检，分享一下体检项目清单：血常规、生化检查、尿液分析、心脏超声、牙科检查。虽然花费不小，但为了猫咪健康很值得！', 5, '健康知识', '#健康知识,#体检,#医疗', 102, 28, 278, false, true, '2024-06-03 11:00:00');

-- 插入测试评论
INSERT INTO comments (content, post_id, user_id, like_count, created_at) VALUES
                                                                             ('恭喜恭喜！我家猫咪也刚学会击掌，训练了三个月呢！', 1, 2, 5, '2024-06-01 11:00:00'),
                                                                             ('用的什么零食训练的呀？求推荐！', 1, 3, 3, '2024-06-01 11:30:00'),
                                                                             ('同求训练方法！我家布偶对吃的没兴趣怎么办？', 1, 4, 2, '2024-06-01 12:00:00'),
                                                                             ('饮食计划很详细，感谢分享！自制猫饭的配方能具体说说吗？', 2, 1, 8, '2024-06-01 15:00:00'),
                                                                             ('我家猫之前也这样，后来我调整了喂食时间，晚上睡前喂最后一顿，效果好多了。', 3, 5, 12, '2024-06-02 10:00:00'),
                                                                             ('试试睡前用逗猫棒玩半小时，把精力耗尽！', 3, 1, 7, '2024-06-02 10:30:00'),
                                                                             ('我家猫还会开抽屉，真是聪明又头疼！', 4, 3, 4, '2024-06-02 17:00:00'),
                                                                             ('体检真的很重要，我家猫就是体检发现肾脏问题的，早发现早治疗！', 5, 2, 9, '2024-06-03 12:00:00');

-- 插入品种百科数据
INSERT INTO breeds (name, english_name, origin, hair_type, body_type, temperament, lifespan, weight, description, image_url, tags, is_hot, is_recommended, created_at) VALUES
('布偶猫', 'Ragdoll', '美国', '长毛', '大型', '温顺、粘人、安静', '12-17年', '4.5-9kg', '布偶猫是现存体型最大、体重最重的家猫之一。它们性格极其温顺，被抱起时会全身放松如同布偶，因此得名。布偶猫有着蓝色的眼睛和半长毛的被毛，非常适合家庭饲养。', 'images/breed/ragdoll/ragdoll-01.jpg', '长毛,大型,温顺', true, true, NOW()),
('英国短毛猫', 'British Shorthair', '英国', '短毛', '中型', '安静、温和、独立', '12-20年', '4-8kg', '英国短毛猫是最古老的猫品种之一，以其圆脸、圆眼和密集的短毛而闻名。它们性格温和安静，不太粘人但很忠诚，适合上班族饲养。最常见的颜色是蓝灰色，即"英短蓝猫"。', 'images/breed/british-shorthair/british-shorthair-01.jpg', '短毛,圆脸,安静', true, false, NOW()),
('缅因猫', 'Maine Coon', '美国缅因州', '长毛', '大型', '聪明、友善、活泼', '10-15年', '5-11kg', '缅因猫是北美最古老的自然品种之一，体型巨大，被誉为"温柔的巨人"。它们有着浓密的长毛、大耳朵和蓬松的尾巴，性格聪明友善，善于与人互动，甚至可以学会拴绳散步。', 'images/breed/maine-coon/maine-coon-01.jpg', '长毛,大型,聪明', false, true, NOW()),
('暹罗猫', 'Siamese', '泰国', '短毛', '中型', '活泼、话多、忠诚', '15-20年', '3-5kg', '暹罗猫是世界上最有名的猫品种之一，以其独特的重点色被毛和深蓝色杏仁眼而闻名。它们性格非常活泼外向，喜欢"说话"（叫声响亮），对主人极度忠诚，有"猫中之狗"的称号。', 'images/breed/siamese/siamese-01.jpg', '短毛,中型,活泼', true, false, NOW()),
('波斯猫', 'Persian', '波斯（伊朗）', '长毛', '中型', '安静、优雅、温和', '12-17年', '3-5.5kg', '波斯猫是最古老的猫品种之一，以其扁平的脸部、华丽的长毛和温文尔雅的性格而闻名。它们安静优雅，喜欢安静地待在家里，需要每天梳理毛发。波斯猫是贵族气质的代表品种。', 'images/breed/persian/persian-01.jpg', '长毛,中型,优雅', false, true, NOW()),
('美国短毛猫', 'American Shorthair', '美国', '短毛', '中型', '温和、独立、强壮', '15-20年', '4-7kg', '美国短毛猫是美国的本土品种，由工作猫演化而来。它们体格健壮，性格温和独立，容易照料。最经典的毛色是银虎斑，有着漂亮的螺旋花纹。美短适应力强，适合各种家庭环境。', 'images/breed/american-shorthair/american-shorthair-01.jpg', '短毛,中型,强壮', false, false, NOW());

-- 插入测试留言反馈
INSERT INTO feedbacks (name, email, content, user_id, status, created_at) VALUES
('猫咪小管家', 'cat_manager@example.com', '网站界面非常漂亮，金色主题很有质感！希望能增加猫咪品种对比功能。', 1, 'VIEWED', '2024-06-02 10:00:00'),
('橘座铲屎官', 'orange_cat@example.com', '建议在社区互动页面增加按品种筛选帖子的功能，方便找到同品种猫友。', 2, 'PENDING', '2024-06-03 14:30:00');