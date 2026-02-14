package AMC_model;

public class Comment {
    private String customerId;
    private String customerName;
    private String roleId;
    private String roleName;
    private String rating;
    private String date;
    private String commentText;

    public Comment(String customerId, String customerName,
                   String roleId, String roleName,
                   String rating, String date, String commentText) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.roleId = roleId;
        this.roleName = roleName;
        this.rating = rating;
        this.date = date;
        this.commentText = commentText;
    }

    // Getters
    public String getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public String getRoleId() { return roleId; }
    public String getRoleName() { return roleName; }
    public String getRating() { return rating; }
    public String getDate() { return date; }
    public String getCommentText() { return commentText; }

    @Override
    public String toString() {
        return customerId + "," + customerName + "," + roleId + "," + roleName + "," +
                rating + "," + date + "," + commentText;
    }

    public String toWrite(){
        return customerId + "," + roleId + "," + commentText + "," +
                rating + "," + date;
    }
}
