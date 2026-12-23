package solid.repo;

import solid.model.Member;

import java.util.List;
import java.util.Optional;

/**
 * Persistence abstraction for {@link Member} records.
 *
 * <p><strong>ISP &amp; DIP:</strong> {@code MemberService} and {@code LoanService} depend only on
 * member persistence operations rather than concrete database details.
 */
public interface IMemberRepository {
    void save(Member member);

    Optional<Member> findById(String memberId);

    List<Member> findAllMembers();
}
