package solid.interfaces;

import solid.model.Member;

import java.util.List;
import java.util.Optional;

/**
 * Role-specific interface for member registration and lookup.
 *
 * <p><strong>ISP:</strong> Separates patron administration from book catalog and loan workflows.
 */
public interface IMemberManager {
    void registerMember(Member member);

    Optional<Member> findMemberById(String memberId);

    List<Member> getAllMembers();
}
