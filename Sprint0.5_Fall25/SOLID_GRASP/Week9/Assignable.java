public interface Assignable {
    void assignTo(TeamMember member);
    TeamMember getAssignee();
    boolean isAssigned();
}