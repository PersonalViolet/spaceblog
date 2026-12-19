# 建表

## X

X代表用户端的数据库表前缀

## 增量迁移

Docker 首次初始化会执行 `SQL/` 顶层的建表脚本。已有数据库按版本手动执行 `SQL/migrations/` 下对应的增量脚本。

- 广告排序上线前执行一次 [advertisement_sort_order.sql](SQL/migrations/advertisement_sort_order.sql)。旧广告默认排序值为 0，回滚说明见脚本。
