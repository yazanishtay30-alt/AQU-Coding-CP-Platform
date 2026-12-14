package com.aqu.coding.auth.storage;

import com.aqu.coding.auth.model.UserAccount;
import java.util.List;
import java.util.Optional;

public interface AccountRepository {
    Optional<UserAccount> find(String universityId);
    void create(UserAccount account);
    void update(UserAccount account);
    void changeRole(UserAccount account);
    List<UserAccount> all();
}
