package biblioteca.data;

import biblioteca.model.Member;

import java.util.List;
import java.util.Optional;

/**
 * Os membros da biblioteca, em memória.
 */
public final class MemberRepository {

    private final List<Member> members;

    public MemberRepository(List<Member> members) {
        this.members = List.copyOf(members);
    }

    public List<Member> members() {
        return members;
    }

    public Optional<Member> findMember(int id) {
        return members.stream().filter(member -> member.id() == id).findFirst();
    }
}
