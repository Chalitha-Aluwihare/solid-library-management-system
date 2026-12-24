package service;

import interfaces.MemberOperations;
import model.GuestMember;
import model.Member;
import repo.LibraryDatabase;

/** Member 1 (SRP) - Registers members and looks them up by ID. */
public class MemberService implements MemberOperations {
    private final LibraryDatabase db;

    public MemberService(LibraryDatabase db) {
        this.db = db;
    }

    @Override
    public void registerMember(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("A member is required.");
        }
        validateRegistration(member);
        if (db.getMembers().putIfAbsent(member.getId(), member) != null) {
            throw new IllegalArgumentException("Duplicate member ID: " + member.getId());
        }
    }

    private void validateRegistration(Member member) {
        if (!member.getType().equals("STUDENT") && !member.getType().equals("FACULTY")
                && !(member instanceof GuestMember)) {
            throw new IllegalArgumentException("Unknown member type: " + member.getType());
        }
        if (!member.getChannel().equals("EMAIL") && !member.getChannel().equals("SMS")
                && !member.getChannel().equals("PUSH")) {
            throw new IllegalArgumentException("Unknown notification channel: " + member.getChannel());
        }
    }

    @Override
    public Member findMember(String id) {
        Member member = db.getMembers().get(id);
        if (member == null) {
            throw new IllegalArgumentException("Unknown member: " + id);
        }
        return member;
    }
}
