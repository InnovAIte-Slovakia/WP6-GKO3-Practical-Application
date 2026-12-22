// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
package com.gratex.bl.gko.security;

import com.gratex.bl.gko.ClassType;
import com.gratex.bl.interfaces.EntityContext;
import com.gratex.bl.object.ListExt;
import com.gratex.bl.object.MapExt;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Per-user snapshot of project membership and project member roles.
 *
 * <ul>
 *   <li>{@code memberProjects} - projects the user is directly assigned to, plus all their descendant projects</li>
 *   <li>{@code roleProjects} - for every project member role flag (see {@link #ROLES}), the projects on which the
 *   user is <b>directly</b> assigned with that role</li>
 * </ul>
 * Entity based checks ({@code ...(EntityContext)}) evaluate the project hierarchy of the entity
 * (see {@link #parentProjectCodes(EntityContext)}), so a role granted on an ancestor project applies to all entities below it.
 */
public class UserProjectSecurity {

    public static final String ADMIN = "admin";
    public static final String APPROVER = "approver";
    public static final String TESTER = "tester";
    public static final String SOLVER = "solver";
    public static final String ANALYST = "analyst";
    public static final String SUPERVISOR = "supervisor";
    public static final String SALES_USER = "salesUser";

    /** All role flags of the project member entity. */
    public static final List<String> ROLES = List.of(ADMIN, APPROVER, TESTER, SOLVER, ANALYST, SUPERVISOR, SALES_USER);

    private final Set<String> memberProjects;
    private final Map<String, Set<String>> roleProjects;

    public UserProjectSecurity() {
        memberProjects = new HashSet<>();
        roleProjects = new HashMap<>();
    }

    public UserProjectSecurity(Set<String> userProjects, Map<String, Set<String>> roleProjects) {
        if (userProjects == null)
            throw new IllegalArgumentException("userProjects cannot be null");
        this.memberProjects = userProjects;
        this.roleProjects = roleProjects == null ? new HashMap<>() : roleProjects;
    }

    public Set<String> getMemberProjects() {
        return memberProjects;
    }

    /**
     * @return projects where the user holds the given role flag (never null)
     */
    public Set<String> getRoleProjects(String role) {
        Set<String> projects = roleProjects.get(role);
        return projects == null ? Collections.emptySet() : projects;
    }

    public Set<String> getAdminProjects() {
        return getRoleProjects(ADMIN);
    }

    public Set<String> getApproverProjects() {
        return getRoleProjects(APPROVER);
    }

    public Set<String> getTesterProjects() {
        return getRoleProjects(TESTER);
    }

    public Set<String> getSolverProjects() {
        return getRoleProjects(SOLVER);
    }

    public Set<String> getAnalystProjects() {
        return getRoleProjects(ANALYST);
    }

    public Set<String> getSupervisorProjects() {
        return getRoleProjects(SUPERVISOR);
    }

    public Set<String> getSalesUserProjects() {
        return getRoleProjects(SALES_USER);
    }

    // ---- project code based checks -------------------------------------------------------------------------------

    public boolean isMember(String projectCode) {
        return projectCode != null && memberProjects.contains(projectCode);
    }

    public boolean hasRole(String projectCode, String role) {
        return projectCode != null && getRoleProjects(role).contains(projectCode);
    }

    public boolean isMemberOfAny(Collection<String> projectCodes) {
        for (String code : projectCodes) {
            if (isMember(code))
                return true;
        }
        return false;
    }

    public boolean hasRoleInAny(Collection<String> projectCodes, String role) {
        for (String code : projectCodes) {
            if (hasRole(code, role))
                return true;
        }
        return false;
    }

    /**
     * @return true when the user holds at least one of the given roles on any of the given projects
     */
    public boolean hasAnyRoleInAny(Collection<String> projectCodes, String... roles) {
        for (String role : roles) {
            if (hasRoleInAny(projectCodes, role))
                return true;
        }
        return false;
    }

    // ---- entity based checks -------------------------------------------------------------------------------------

    /**
     * Collects codes of the projects the entity belongs to: all {@code PRJ} items of its {@code path}
     * and, if the entity is itself a project, its own code.
     */
    public static Set<String> parentProjectCodes(EntityContext ctx) {
        Set<String> codes = new LinkedHashSet<>();
        MapExt entity = ctx.getEntityMap();

        ListExt<MapExt> path = entity.list("path");
        if (path != null) {
            for (MapExt item : path) {
                if ("PRJ".equals(item.string("classType"))) {
                    String parentId = item.string("parentId");
                    if (parentId != null)
                        codes.add(parentId);
                }
            }
        }

        Object modelBean = ctx.getRepository().getModelBean();
        if (modelBean instanceof ClassType && "PRJ".equals(((ClassType) modelBean).getClassType())) {
            String code = entity.string("code");
            if (code != null)
                codes.add(code);
        }

        return codes;
    }

    /**
     * create-info builds the model before init rules compute the parent path, so there is no project to check yet.
     * Membership/role checks are still enforced on create/update, where the path is already resolved.
     */
    public static boolean isPathUnresolved(EntityContext ctx) {
        return ctx.getEntityMap().list("path") == null;
    }

    /**
     * @return true if the user is a member of any project the entity belongs to
     */
    public boolean isMember(EntityContext ctx) {
        return isMemberOfAny(parentProjectCodes(ctx));
    }

    /**
     * @return true if the user holds the role on any project the entity belongs to
     */
    public boolean hasRole(EntityContext ctx, String role) {
        return role != null && hasRoleInAny(parentProjectCodes(ctx), role);
    }

    /**
     * @return true if the user holds at least one of the roles on any project the entity belongs to
     */
    public boolean hasAnyRole(EntityContext ctx, String... roles) {
        return hasAnyRoleInAny(parentProjectCodes(ctx), roles);
    }

    public String tag() {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            for (var e : new TreeSet<>(memberProjects)) md.update(e.getBytes(StandardCharsets.UTF_8));
            for (var role : new TreeMap<>(roleProjects).entrySet()) {
                md.update(role.getKey().getBytes(StandardCharsets.UTF_8));
                for (var e : new TreeSet<>(role.getValue())) md.update(e.getBytes(StandardCharsets.UTF_8));
            }
            return Base64.getEncoder().encodeToString(md.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

}
