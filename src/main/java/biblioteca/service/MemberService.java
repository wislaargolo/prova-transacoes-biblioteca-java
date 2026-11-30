package biblioteca.service;

import biblioteca.data.MemberRepository;
import biblioteca.exception.NotFoundException;
import biblioteca.model.Member;

import java.util.List;

/**
 * Os membros da biblioteca.
 */
public final class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    /** Todos os membros, na ordem em que estão cadastrados. */
    public List<Member> members() {
        return memberRepository.members();
    }

    public Member getMember(int id) {
        return memberRepository.findMember(id)
                .orElseThrow(() -> new NotFoundException("membro", id));
    }
}