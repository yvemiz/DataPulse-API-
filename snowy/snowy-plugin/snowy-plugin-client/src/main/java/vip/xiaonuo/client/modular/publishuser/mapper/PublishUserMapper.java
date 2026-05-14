package vip.xiaonuo.client.modular.publishuser.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import vip.xiaonuo.client.modular.publishuser.entity.PublishUser;

/**
 * Publish mapper.
 */
public interface PublishUserMapper extends BaseMapper<PublishUser> {

    @Update("UPDATE api_metadata SET publish_id = #{publishId} WHERE api_id = #{apiId}")
    int updateMetadataPublishId(@Param("apiId") String apiId, @Param("publishId") String publishId);
}
