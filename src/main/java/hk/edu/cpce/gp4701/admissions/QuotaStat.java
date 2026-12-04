package hk.edu.cpce.gp4701.admissions;

public class QuotaStat {
    private final Long programmeId;
    private final String programmeName;
    private final Byte level;
    private final int seatLimit;
    private final long occupied;
    private final long waitlisted;
    private final long remaining;

    public QuotaStat(Long programmeId, String programmeName, Integer level, int seatLimit,
                     long occupied, long waitlisted) {
        this.programmeId = programmeId;
        this.programmeName = programmeName;
        this.level = level == null ? null : level.byteValue();
        this.seatLimit = seatLimit;
        this.occupied = occupied;
        this.waitlisted = waitlisted;
        this.remaining = Math.max(0, seatLimit - occupied);
    }

    public Long getProgrammeId() {
        return programmeId;
    }

    public String getProgrammeName() {
        return programmeName;
    }

    public Byte getLevel() {
        return level;
    }

    public int getSeatLimit() {
        return seatLimit;
    }

    public long getOccupied() {
        return occupied;
    }

    public long getWaitlisted() {
        return waitlisted;
    }

    public long getRemaining() {
        return remaining;
    }
}