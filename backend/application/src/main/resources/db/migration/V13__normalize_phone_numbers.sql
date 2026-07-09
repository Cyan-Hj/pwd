-- 清理手机号里的不可见字符/空格，防止页面看起来相同但数据库实际不同
-- 例：'\t 13900000003' 与 '13900000003' 会被视为重复，这里删除脏数据账号，保留正常账号

-- 删除：去掉空白后与某个已有正常手机号相同的脏账号
DELETE dirty
FROM user_account dirty
JOIN user_account clean
  ON clean.id <> dirty.id
 AND clean.phone = TRIM(REPLACE(REPLACE(REPLACE(REPLACE(dirty.phone, CHAR(9), ''), CHAR(10), ''), CHAR(13), ''), ' ', ''))
WHERE dirty.phone <> TRIM(REPLACE(REPLACE(REPLACE(REPLACE(dirty.phone, CHAR(9), ''), CHAR(10), ''), CHAR(13), ''), ' ', ''));

-- 对剩余账号做手机号规范化（去掉空格、Tab、换行、回车）
UPDATE user_account
SET phone = TRIM(REPLACE(REPLACE(REPLACE(REPLACE(phone, CHAR(9), ''), CHAR(10), ''), CHAR(13), ''), ' ', ''))
WHERE phone <> TRIM(REPLACE(REPLACE(REPLACE(REPLACE(phone, CHAR(9), ''), CHAR(10), ''), CHAR(13), ''), ' ', ''));
