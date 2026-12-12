package com.blog.service;

import com.blog.entity.Category;
import com.blog.entity.Tag;
import com.blog.mapper.CategoryMapper;
import com.blog.mapper.TagMapper;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TaxonomyService {
    private final CategoryMapper categories;
    private final TagMapper tags;

    public TaxonomyService(CategoryMapper categories, TagMapper tags) {
        this.categories = categories;
        this.tags = tags;
    }

    public List<Category> categories() { return categories.findAll(); }
    public List<Tag> tags() { return tags.findAll(); }
    public int categoryCount() { return categories.count(); }
    public int tagCount() { return tags.count(); }
    public Category category(int id) {
        Category c = categories.findById(id);
        if (c == null) throw notFound("分类");
        return c;
    }
    public Tag tag(int id) {
        Tag t = tags.findById(id);
        if (t == null) throw notFound("标签");
        return t;
    }

    @Transactional
    public void saveCategory(Integer id,String name,String description) {
        name = validName(name,"分类");
        description = description == null ? "" : description.strip();
        if (description.length() > 200) throw new IllegalArgumentException("分类说明不能超过200个字符");
        if (id != null && categories.lockById(id) == null) throw notFound("分类");
        try {
            if (id == null) categories.insert(name,description);
            else categories.update(id,name,description);
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("分类名称已存在");
        }
    }

    @Transactional
    public void saveTag(Integer id,String name) {
        name = validName(name,"标签");
        if (id != null && tags.lockById(id) == null) throw notFound("标签");
        try {
            if (id == null) tags.insert(name);
            else tags.update(id,name);
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("标签名称已存在");
        }
    }

    @Transactional
    public void deleteCategory(int id) {
        if (categories.lockById(id) == null) throw notFound("分类");
        if (categories.countArticles(id) > 0) throw new IllegalArgumentException("该分类下仍有文章，不能删除");
        try { categories.delete(id); }
        catch (DataIntegrityViolationException e) { throw new IllegalArgumentException("该分类仍被使用，不能删除"); }
    }

    @Transactional
    public void deleteTag(int id) {
        if (tags.lockById(id) == null) throw notFound("标签");
        if (tags.countArticles(id) > 0) throw new IllegalArgumentException("该标签仍被文章使用，不能删除");
        tags.delete(id);
    }

    private String validName(String name,String type) {
        name = name == null ? "" : name.strip();
        if (name.isEmpty() || name.length() > 50) throw new IllegalArgumentException(type+"名称不能为空且不能超过50个字符");
        return name;
    }
    private ResponseStatusException notFound(String type) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND,type+"不存在");
    }
}
