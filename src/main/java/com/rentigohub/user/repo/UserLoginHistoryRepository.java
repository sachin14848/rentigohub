package com.rentigohub.user.repo;

import com.rentigohub.common.repo.SoftDeleteRepository;
import com.rentigohub.user.entity.UserLoginHistory;

public interface UserLoginHistoryRepository extends SoftDeleteRepository<UserLoginHistory, Long> {
}
