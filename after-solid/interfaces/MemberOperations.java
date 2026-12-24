package interfaces;

import model.Member;

/**
 * ISP — Segregated membership contract extracted from {@code LibraryOperations}.
 *
 * <p>Member registration desks depend only on registering and looking up patrons.
 */
public interface MemberOperations {
    void registerMember(Member member);

    Member findMember(String id);
}
