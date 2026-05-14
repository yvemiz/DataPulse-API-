package vip.xiaonuo.client.modular.subscribeuser.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.xiaonuo.client.modular.subscribeuser.entity.SubscribeUser;
import vip.xiaonuo.client.modular.subscribeuser.param.SubscribeUserApiIdParam;
import vip.xiaonuo.client.modular.subscribeuser.result.SubscribeUserResult;
import vip.xiaonuo.client.modular.subscribeuser.result.SubscribeUserStatusResult;

import java.util.List;

public interface SubscribeUserService extends IService<SubscribeUser> {

    void subscribe(SubscribeUserApiIdParam subscribeUserApiIdParam);

    void cancel(SubscribeUserApiIdParam subscribeUserApiIdParam);

    SubscribeUserStatusResult status(String apiId);

    SubscribeUserStatusResult callPermission(String apiId);

    List<SubscribeUserResult> myList(Integer status);
}
