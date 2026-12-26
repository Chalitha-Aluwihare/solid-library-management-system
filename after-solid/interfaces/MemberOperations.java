package interfaces;

import model.Member;

public interface MemberOperations {
    void registerMember(Member member);

    Member findMember(String id);
}
