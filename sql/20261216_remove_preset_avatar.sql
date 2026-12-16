-- 预设头像功能下线：清理历史 preset 头像数据
-- 说明：只把旧的预设头像地址置空，自定义上传的头像（/api/files/avatar/...）不受影响
-- 可重复执行

UPDATE sys_user
SET avatar = NULL,
    update_time = NOW()
WHERE avatar LIKE '%/preset-%';

-- 执行后应为空
SELECT id, username, avatar
FROM sys_user
WHERE avatar LIKE '%/preset-%';
