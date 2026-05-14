package vip.xiaonuo.client.modular.subscribeuser.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import vip.xiaonuo.client.modular.subscribeuser.entity.SubscribeUser;

public interface SubscribeUserMapper extends BaseMapper<SubscribeUser> {

    @Update("UPDATE api_metadata SET subscribe_count = IFNULL(subscribe_count, 0) + 1 WHERE api_id = #{apiId}")
    void increaseSubscribeCount(@Param("apiId") String apiId);

    @Update("UPDATE api_metadata SET subscribe_count = GREATEST(IFNULL(subscribe_count, 0) - 1, 0) WHERE api_id = #{apiId}")
    void decreaseSubscribeCount(@Param("apiId") String apiId);
}
