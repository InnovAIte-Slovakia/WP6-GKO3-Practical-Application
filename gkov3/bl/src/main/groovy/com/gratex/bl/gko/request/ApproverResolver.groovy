package com.gratex.bl.gko.request

import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

@CompileStatic
@Component
class ApproverResolver {

    @Autowired
    UserInfoRepository userInfoRepository

    @Autowired
    EntityRepository departmentRepository

    @Autowired
    EntityRepository divisionRepository

    /**
     * Returns a list of approver user identifiers configured
     * on the requester's department.
     *
     * The method:
     * <ul>
     *   <li>loads the requester user entity</li>
     *   <li>resolves the department assigned to the user</li>
     *   <li>returns the department's approvers as user identifiers</li>
     * </ul>
     *
     * No permission checks or fallbacks are applied.
     *
     * @param requester identifier of the requesting user
     * @return list of user identifiers defined as department approvers;
     *         may be empty if no approvers are configured
     */
    List<String> getDepartmentApprovers(def requester) {
        def user = userInfoRepository.getByEntityId(requester)
        def department = departmentRepository.getByEntityId(user.department)
        department?.approvers as List<String> ?: []
    }

    /**
     * Returns a list of approver user identifiers configured
     * on the department identified by the given department code.
     *
     * The method:
     * <ul>
     *   <li>loads the department entity by its code</li>
     *   <li>returns the department's approvers as user identifiers</li>
     * </ul>
     *
     * No permission checks or fallbacks are applied.
     *
     * @param departmentCode code of the department to read approvers from
     * @return list of user identifiers defined as department approvers;
     *         may be empty if the department is not set or no approvers are configured
     */
    List<String> getApproversForDepartment(def departmentCode) {
        if (!departmentCode) return []
        def department = departmentRepository.getByEntityId(departmentCode)
        department?.approvers as List<String> ?: []
    }

    /**
     * Returns a list of approver user identifiers configured
     * on the division of the department identified by the given department code.
     *
     * The method:
     * <ul>
     *   <li>loads the department entity by its code</li>
     *   <li>resolves the division referenced by the department</li>
     *   <li>returns the division's approvers as user identifiers</li>
     * </ul>
     *
     * No permission checks or fallbacks are applied.
     *
     * @param departmentCode code of the department whose division approvers should be read
     * @return list of user identifiers defined as division approvers;
     *         may be empty if the department or its division is not set or no approvers are configured
     */
    List<String> getApproversForDivision(def departmentCode) {
        if (!departmentCode) return []
        def department = departmentRepository.getByEntityId(departmentCode)
        def division = department?.division ? divisionRepository.getByEntityId(department.division) : null
        division?.approvers as List<String> ?: []
    }

    /**
     * Returns a list of approver user identifiers configured
     * on the requester's division.
     *
     * The method:
     * <ul>
     *   <li>loads the requester user entity</li>
     *   <li>resolves the division assigned to the user</li>
     *   <li>returns the division's approvers as user identifiers</li>
     * </ul>
     *
     * No permission checks or fallbacks are applied.
     *
     * @param requester identifier of the requesting user
     * @return list of user identifiers defined as division approvers;
     *         may be empty if no approvers are configured
     */
    List<String> getDivisionApprovers(def requester) {
        def user = userInfoRepository.getByEntityId(requester)
        def division = divisionRepository.getByEntityId(user.division)
        division?.approvers as List<String> ?: []
    }

/**
 * Returns a combined, de-duplicated list of approver user identifiers
 * from both the requester's department and division.
 *
 * The method:
 * <ul>
 *   <li>loads the requester user entity</li>
 *   <li>resolves the user's department (if present) and reads its approvers</li>
 *   <li>resolves the user's division (if present) and reads its approvers</li>
 *   <li>merges both lists while removing duplicates (preserving order)</li>
 * </ul>
 *
 * De-duplication is performed by user identifier, keeping the first occurrence
 * (i.e., department approvers have priority in ordering over division approvers).
 * No permission checks are performed.
 *
 * @param requester identifier of the requesting user
 * @return ordered list of unique approver identifiers; may be empty if none are configured
 */
    List<String> getApprovers(def requester) {
        def user = userInfoRepository.getByEntityId(requester)

        def department = user?.department
                ? departmentRepository.getByEntityId(user.department)
                : null

        def division = user?.division
                ? divisionRepository.getByEntityId(user.division)
                : null

        def approvers = new ArrayList<String>()

        approvers.addAll((List<String>) (department?.approvers ?: []))
        approvers.addAll((List<String>) (division?.approvers ?: []))

        // Remove duplicates while preserving original order
        return approvers.unique(false) as List<String>
    }
}
