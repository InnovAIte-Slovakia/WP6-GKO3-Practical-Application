// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
package com.gratex.bl.gko.security;

import com.gratex.bl.interfaces.EntityContext;
import com.gratex.bl.interfaces.cache.EnumCacheService;
import com.gratex.bl.interfaces.cache.TypedEnumCache;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UserProjectSecurityCache implements InitializingBean {

    @Autowired
    EnumCacheService enumCacheService;

    TypedEnumCache<UserProjectSecurity> typedEnumCache;

    @Override
    public void afterPropertiesSet() throws Exception {
        typedEnumCache = enumCacheService.type(UserProjectSecurity.class);
    }

    public UserProjectSecurity get(Object key) {
        return typedEnumCache.get(key);
    }

    public void release(Object key) {
        typedEnumCache.release(key);
    }

    // ---- entity based checks for an arbitrary user ---------------------------------------------------------------
    // The create-info bypass: create-info builds the model before init rules compute the parent path, so there is
    // no project to check yet; the checks are still enforced on create/update, where the path is already resolved.

    /**
     * @return true if the user is a member of any project the entity belongs to (true while the path is unresolved)
     */
    public boolean isMember(EntityContext ctx, String user) {
        if (user == null)
            return false;
        if (UserProjectSecurity.isPathUnresolved(ctx))
            return true;
        return get(user).isMember(ctx);
    }

    /**
     * @return true if the user holds the role on any project the entity belongs to (true while the path is unresolved)
     */
    public boolean hasRole(EntityContext ctx, String user, String role) {
        if (user == null || role == null)
            return false;
        if (UserProjectSecurity.isPathUnresolved(ctx))
            return true;
        return get(user).hasRole(ctx, role);
    }

    public boolean isCurrentUserMember(EntityContext ctx) {
        return isMember(ctx, ctx.getTransactionContext().getCurrentUser());
    }

    public boolean hasCurrentUserRole(EntityContext ctx, String role) {
        return hasRole(ctx, ctx.getTransactionContext().getCurrentUser(), role);
    }

    /**
     * Strict variant without the create-info bypass.
     *
     * @return true if the current user holds at least one of the roles on any project the entity belongs to
     */
    public boolean hasCurrentUserAnyRole(EntityContext ctx, String... roles) {
        String user = ctx.getTransactionContext().getCurrentUser();
        if (user == null)
            return false;
        return get(user).hasAnyRole(ctx, roles);
    }
}
