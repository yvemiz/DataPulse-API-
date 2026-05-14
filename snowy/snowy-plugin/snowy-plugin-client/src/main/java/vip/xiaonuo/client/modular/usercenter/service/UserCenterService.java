package vip.xiaonuo.client.modular.usercenter.service;

import vip.xiaonuo.client.modular.usercenter.param.UserCenterMyApiIdParam;
import vip.xiaonuo.client.modular.usercenter.param.UserCenterMyApiQueryParam;
import vip.xiaonuo.client.modular.usercenter.param.UserCenterMyApiUpdateParam;
import vip.xiaonuo.client.modular.usercenter.param.UserCenterMyCommentQueryParam;
import vip.xiaonuo.client.modular.usercenter.param.UserCenterMyPostIdParam;
import vip.xiaonuo.client.modular.usercenter.param.UserCenterMyPostQueryParam;
import vip.xiaonuo.client.modular.usercenter.param.UserCenterMyPostUpdateParam;
import vip.xiaonuo.client.modular.usercenter.param.UserCenterMySubscribeQueryParam;
import vip.xiaonuo.client.modular.usercenter.param.UserCenterProfileUpdateParam;
import vip.xiaonuo.client.modular.usercenter.result.UserCenterMyApiResult;
import vip.xiaonuo.client.modular.usercenter.result.UserCenterMyCommentResult;
import vip.xiaonuo.client.modular.usercenter.result.UserCenterMyPostResult;
import vip.xiaonuo.client.modular.usercenter.result.UserCenterMySubscribeResult;
import vip.xiaonuo.client.modular.usercenter.result.UserCenterProfileResult;
import vip.xiaonuo.client.modular.usercenter.result.UserCenterStatResult;

import java.util.List;

public interface UserCenterService {

    UserCenterProfileResult profile();

    void updateProfile(UserCenterProfileUpdateParam userCenterProfileUpdateParam);

    UserCenterStatResult stat();

    List<UserCenterMyApiResult> myApiList(UserCenterMyApiQueryParam userCenterMyApiQueryParam);

    UserCenterMyApiResult myApiDetail(UserCenterMyApiIdParam userCenterMyApiIdParam);

    void updateMyApi(UserCenterMyApiUpdateParam userCenterMyApiUpdateParam);

    void onlineMyApi(UserCenterMyApiIdParam userCenterMyApiIdParam);

    void offlineMyApi(UserCenterMyApiIdParam userCenterMyApiIdParam);

    void resubmitMyApi(UserCenterMyApiIdParam userCenterMyApiIdParam);

    List<UserCenterMyPostResult> myPostList(UserCenterMyPostQueryParam userCenterMyPostQueryParam);

    UserCenterMyPostResult myPostDetail(String postId);

    void updateMyPost(UserCenterMyPostUpdateParam userCenterMyPostUpdateParam);

    void onlineMyPost(UserCenterMyPostIdParam userCenterMyPostIdParam);

    void offlineMyPost(UserCenterMyPostIdParam userCenterMyPostIdParam);

    void resubmitMyPost(UserCenterMyPostIdParam userCenterMyPostIdParam);

    List<UserCenterMySubscribeResult> mySubscribeList(UserCenterMySubscribeQueryParam userCenterMySubscribeQueryParam);

    List<UserCenterMyCommentResult> myCommentList(UserCenterMyCommentQueryParam userCenterMyCommentQueryParam);
}
