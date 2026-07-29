# search

## es

### sync

#### article

- last_time
  - String数据结构；存储最后es同步的时间戳
- failed_ids
  - set数据结构；存储同步失败的文章id



# articles

## views

### delta

hash数据结构；临时存放游览量

存储的值：{游览变化量}

### users

#### :{userId}

Redis Set数据结构；

存储的值：{articleId}

SADD article:viewed:user:1001 12345

## comments

### {commentId}

hash数据结构；

key存储userId，value存储对评论的状态(点赞/拉踩/无状态)

- key：{userId}
- value: {type} 

### showstatus

#### users

##### ts

###### :{userId}

Sorted Set数据结构

分数为时间戳

值为：{commentId}

##### data

###### :{userId}

hash数据结构，0为无状态，1为点赞，-1为拉踩

存储的键：{commentId}

存储的值：{1}



### likes

#### delta

hash数据结构；临时存放点赞量

存储的键：{commentId}

存储的值：{点赞变化量}

#### users

##### :{userId}

Redis Set数据结构；

存储的值：{commentId}

### dislikes

#### delta

hash数据结构；临时存放拉踩量

存储的键：{commentId}

存储的值：{拉踩变化量}

#### users

##### :{userId}

Redis Set数据结构；

存储的值：{commentId}

### stateless

#### users

##### :{userId}

Redis Set数据结构；

存储的值：{commentId}

## likes

### users

#### :{userId}

Redis Hash数据结构；

field=articleId，value=1 表示已点赞 / 0 表示已取消

HSET articles:likes:users:1001 12345 1

## stars

### users

#### :{userId}

Redis Hash数据结构；

field=articleId，value=1 表示已收藏 / 0 表示已取消

HSET articles:stars:users:1001 12345 1