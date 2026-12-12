package com.blog.mapper;
import com.blog.entity.Category;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface CategoryMapper {
    @Select("SELECT COUNT(*) FROM categories")
    int count();
    @Select("SELECT id, name, description FROM categories ORDER BY id")
    List<Category> findAll();
    @Select("SELECT COUNT(*) FROM categories WHERE id=#{id}")
    int exists(@Param("id") int id);

    @Select("SELECT id,name,description FROM categories WHERE id=#{id}")
    Category findById(@Param("id") int id);
    @Select("SELECT id,name,description FROM categories WHERE id=#{id} FOR UPDATE")
    Category lockById(@Param("id") int id);
    @Select("SELECT COUNT(*) FROM articles WHERE category_id=#{id}")
    int countArticles(@Param("id") int id);
    @Insert("INSERT INTO categories(name,description) VALUES(#{name},#{description})")
    int insert(@Param("name") String name,@Param("description") String description);
    @Update("UPDATE categories SET name=#{name},description=#{description} WHERE id=#{id}")
    int update(@Param("id") int id,@Param("name") String name,@Param("description") String description);
    @Delete("DELETE FROM categories WHERE id=#{id}")
    int delete(@Param("id") int id);
}
