package vip.xiaonuo.client.modular.userhome.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.xiaonuo.auth.core.util.StpClientUtil;
import vip.xiaonuo.client.modular.commentuser.entity.Commentuser;
import vip.xiaonuo.client.modular.commentuser.mapper.CommentuserMapper;
import vip.xiaonuo.client.modular.forumcommentuser.entity.ForumCommentUser;
import vip.xiaonuo.client.modular.forumcommentuser.mapper.ForumCommentUserMapper;
import vip.xiaonuo.client.modular.publishuser.entity.PublishUser;
import vip.xiaonuo.client.modular.publishuser.mapper.PublishUserMapper;
import vip.xiaonuo.client.modular.user.entity.ClientUser;
import vip.xiaonuo.client.modular.user.service.ClientUserService;
import vip.xiaonuo.client.modular.userhome.result.UserHomeDetailResult;
import vip.xiaonuo.client.modular.userhome.service.UserHomeService;
import vip.xiaonuo.common.exception.CommonException;

@Service
public class UserHomeServiceImpl implements UserHomeService {

    private static final int PUBLISH_TYPE_API = 1;
    private static final int PUBLISH_TYPE_POST = 2;
    private static final int AUDIT_STATUS_APPROVED = 1;

    @Resource
    private ClientUserService clientUserService;

    @Resource
    private PublishUserMapper publishUserMapper;

    @Resource
    private CommentuserMapper commentuserMapper;

    @Resource
    private ForumCommentUserMapper forumCommentUserMapper;

    @Override
    public UserHomeDetailResult detail(String userId) {
        ClientUser clientUser = clientUserService.getById(userId);
        if (ObjectUtil.isEmpty(clientUser)) {
            throw new CommonException("User does not exist");
        }

        String currentUserId = StpClientUtil.getLoginIdAsString();
        boolean isSelf = ObjectUtil.equal(currentUserId, userId);

        UserHomeDetailResult result = new UserHomeDetailResult();
        result.setUserId(clientUser.getId());
        result.setAccount(clientUser.getAccount());
        result.setName(clientUser.getName());
        result.setNickname(clientUser.getNickname());
        result.setAvatar(clientUser.getAvatar());
        result.setSignature(clientUser.getSignature());
        result.setGender(clientUser.getGender());
        result.setCollege(clientUser.getCollege());
        result.setEducation(clientUser.getEducation());
        result.setCreateTime(clientUser.getCreateTime());
        result.setApiCount(countPublish(userId, PUBLISH_TYPE_API));
        result.setPostCount(countPublish(userId, PUBLISH_TYPE_POST));
        result.setCommentCount(countComment(userId));
        result.setIsSelf(isSelf);
        result.setCanChat(!isSelf);
        result.setChatUserId(userId);
        return result;
    }

    private Long countPublish(String userId, Integer publishType) {
        return publishUserMapper.selectCount(new LambdaQueryWrapper<PublishUser>()
                .eq(PublishUser::getUserId, userId)
                .eq(PublishUser::getPublishType, publishType)
                .eq(PublishUser::getAuditStatus, AUDIT_STATUS_APPROVED));
    }

    private Long countComment(String userId) {
        long apiCommentCount = commentuserMapper.selectCount(new LambdaQueryWrapper<Commentuser>()
                .eq(Commentuser::getUserId, userId));
        long forumCommentCount = forumCommentUserMapper.selectCount(new LambdaQueryWrapper<ForumCommentUser>()
                .eq(ForumCommentUser::getUserId, userId));
        return apiCommentCount + forumCommentCount;
    }
}
