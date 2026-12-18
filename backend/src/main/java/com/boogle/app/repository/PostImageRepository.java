package com.boogle.app.repository;

import com.boogle.app.entity.PostImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface PostImageRepository extends JpaRepository<PostImage, Long> {

    @Query("select i.post.id as postId, i.id as imageId from PostImage i "
            + "where i.post.id in (:postIds) order by i.sortOrder asc, i.id asc")
    List<ImageRef> findRefs(@Param("postIds") Collection<Long> postIds);

    @Query("select i from PostImage i where i.post.id = :postId order by i.sortOrder asc, i.id asc")
    List<PostImage> findByPostIdOrdered(@Param("postId") Long postId);

    interface ImageRef {
        Long getPostId();

        Long getImageId();
    }
}
