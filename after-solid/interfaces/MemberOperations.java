package interfaces;

import model.Member;

/** Registers readers and retrieves their details by ID. */
public interface MemberOperations {
    void registerMember(Member member);

    Member findMember(String id);
}
