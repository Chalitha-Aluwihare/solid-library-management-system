package solid.service;

import solid.interfaces.IMemberManager;
import solid.model.Member;
import solid.repo.IMemberRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Service handling library member registration and lookup only.
 *
 * <p><strong>SRP:</strong> Only changes when member onboarding or lookup rules change.<br>
 * <strong>ISP:</strong> Implements {@link IMemberManager} only.<br>
 * <strong>LSP:</strong> Accepts any {@link Member} subtype (student, faculty, or guest) seamlessly.<br>
 * <strong>DIP:</strong> Depends on {@link IMemberRepository} injected through the constructor.
 */
public class MemberService implements IMemberManager {

    private final IMemberRepository memberRepository;

    public MemberService(IMemberRepository memberRepository) {
        this.memberRepository = Objects.requireNonNull(memberRepository, "IMemberRepository must not be null.");
    }

    @Override
    public void registerMember(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member must not be null.");
        }
        if (memberRepository.findById(member.getMemberId()).isPresent()) {
            throw new IllegalArgumentException("Member ID already registered: " + member.getMemberId());
        }
        memberRepository.save(member);
    }

    @Override
    public Optional<Member> findMemberById(String memberId) {
        return memberRepository.findById(memberId);
    }

    @Override
    public List<Member> getAllMembers() {
        return memberRepository.findAllMembers();
    }
}
