package vip.xiaonuo.client.modular.forumcommentuser.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import vip.xiaonuo.client.modular.forumcommentuser.entity.ForumCommentUser;

/**
 * 论坛帖子评论 Mapper
 */
public interface ForumCommentUserMapper extends BaseMapper<ForumCommentUser> {

    @Update("UPDATE api_forum_post SET comment_count = IFNULL(comment_count, 0) + 1 WHERE post_id = #{postId}")
    void increasePostCommentCount(@Param("postId") String postId);
}
