package com.yijia.shopping.common.util;

import com.yijia.shopping.entity.common.mongo.SequenceId;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * MongoDB工具
 */
@Component
@RequiredArgsConstructor
public class MongoUtils {

    private final MongoTemplate mongoTemplate;

    /**
     * 获取下一个自增ID
     * 
     * @param collectionName 集合名称
     * @return 下一个ID
     */
    public Long getNextSequence(String collectionName) {
        Query query = new Query(Criteria.where("collectionName").is(collectionName));
        Update update = new Update().inc("seqValue", 1);
        FindAndModifyOptions options = FindAndModifyOptions.options()
                .returnNew(true)
                .upsert(true);

        SequenceId sequence = mongoTemplate.findAndModify(query, update, options, SequenceId.class);
        return sequence != null ? sequence.getSeqValue() : 1L;
    }

    /**
     * 保存文档
     */
    public <T> T save(T entity) {
        return mongoTemplate.save(entity);
    }

    /**
     * 根据ID查询
     */
    public <T> T findById(String id, Class<T> clazz) {
        return mongoTemplate.findById(id, clazz);
    }

    /**
     * 根据条件查询单个
     */
    public <T> T findOne(Query query, Class<T> clazz) {
        return mongoTemplate.findOne(query, clazz);
    }

    /**
     * 根据条件查询列表
     */
    public <T> List<T> find(Query query, Class<T> clazz) {
        return mongoTemplate.find(query, clazz);
    }

    /**
     * 分页查询
     * 
     * @param query    查询条件
     * @param clazz    实体类
     * @param pageNo   页码（从1款始）
     * @param pageSize 每页大小
     * @return 查询结果
     */
    public <T> List<T> findPage(Query query, Class<T> clazz, int pageNo, int pageSize) {
        Pageable pageable = PageRequest.of(pageNo - 1, pageSize);
        query.with(pageable);
        return mongoTemplate.find(query, clazz);
    }

    /**
     * 分页查询（带排序）
     */
    public <T> List<T> findPage(Query query, Class<T> clazz, int pageNo, int pageSize, Sort sort) {
        Pageable pageable = PageRequest.of(pageNo - 1, pageSize, sort);
        query.with(pageable);
        return mongoTemplate.find(query, clazz);
    }

    /**
     * 统计数量
     */
    public <T> long count(Query query, Class<T> clazz) {
        return mongoTemplate.count(query, clazz);
    }

    /**
     * 删除文档
     */
    public <T> void remove(Query query, Class<T> clazz) {
        mongoTemplate.remove(query, clazz);
    }

    /**
     * 根据ID删除
     */
    public <T> void removeById(String id, Class<T> clazz) {
        Query query = new Query(Criteria.where("_id").is(id));
        mongoTemplate.remove(query, clazz);
    }

    /**
     * 批量删除
     */
    public <T> void removeByIds(List<String> ids, Class<T> clazz) {
        Query query = new Query(Criteria.where("_id").in(ids));
        mongoTemplate.remove(query, clazz);
    }

    /**
     * 更新文档
     */
    public <T> void update(Query query, Update update, Class<T> clazz) {
        mongoTemplate.updateFirst(query, update, clazz);
    }

    /**
     * 批量更新
     */
    public <T> void updateMulti(Query query, Update update, Class<T> clazz) {
        mongoTemplate.updateMulti(query, update, clazz);
    }

    /**
     * 判断是否存在
     */
    public <T> boolean exists(Query query, Class<T> clazz) {
        return mongoTemplate.exists(query, clazz);
    }

    /**
     * Upsert操作（update or insert）
     */
    public <T> void upsert(Query query, Update update, Class<T> clazz) {
        mongoTemplate.upsert(query, update, clazz);
    }

    /**
     * 获取MongoTemplate（用于复杂操作）
     */
    public MongoTemplate getMongoTemplate() {
        return mongoTemplate;
    }
}
