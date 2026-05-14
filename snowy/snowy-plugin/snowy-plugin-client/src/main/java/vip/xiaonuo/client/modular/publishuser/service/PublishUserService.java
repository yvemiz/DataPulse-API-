package vip.xiaonuo.client.modular.publishuser.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.xiaonuo.client.modular.publishuser.entity.PublishUser;
import vip.xiaonuo.client.modular.publishuser.param.PublishUserAddParam;
import vip.xiaonuo.client.modular.publishuser.param.PublishUserCreateSubmitParam;
import vip.xiaonuo.client.modular.publishuser.result.PublishUserCreateSubmitResult;
import vip.xiaonuo.client.modular.publishuser.result.PublishUserResult;

import java.util.List;

/**
 * Publish service.
 */
public interface PublishUserService extends IService<PublishUser> {

    PublishUserCreateSubmitResult createAndSubmit(PublishUserCreateSubmitParam publishUserCreateSubmitParam);

    String add(PublishUserAddParam publishUserAddParam);

    List<PublishUserResult> myList(Integer auditStatus);

    PublishUserResult detail(String publishId);
}
