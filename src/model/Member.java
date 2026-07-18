package model;

public class Member {
    private int id;
    private String name, email, mobile, role;
    private double wallet;
    private int points;
    private boolean blocked;

    // Full 8-arg constructor (used by MembersController + anywhere full data is
    // available)
    public Member(int id, String name, String email, String mobile,
            String role, double wallet, int points, boolean blocked) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.mobile = mobile;
        this.role = role;
        this.wallet = wallet;
        this.points = points;
        this.blocked = blocked;
    }

    // 4-arg convenience constructor (used where role/wallet/points are not needed)
    // FIX: was missing, causing MembersController to fail to compile / crash at
    // runtime
    public Member(int id, String name, String email, String mobile) {
        this(id, name, email, mobile, "USER", 0.0, 0, false);
    }

    // ── Getters ───────────────────────────────────────────────────
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getMobile() {
        return mobile;
    }

    public String getRole() {
        return role;
    }

    public double getWallet() {
        return wallet;
    }

    public int getPoints() {
        return points;
    }

    public boolean isBlocked() {
        return blocked;
    }

    @Override
    public String toString() {
        return name;
    }
}
