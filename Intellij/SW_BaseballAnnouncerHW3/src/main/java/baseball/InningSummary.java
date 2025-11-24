package baseball;

import java.util.Objects;

/**
 * 單局統計摘要
 */
public class InningSummary {
    private final int runs;
    private final int hits;
    private final int outs;
    private final int leftOnBase;
    private final String baseState;
    private final boolean[] bases;

    public InningSummary(int runs, int hits, int outs, int leftOnBase, String baseState, boolean[] bases) {
        this.runs = runs;
        this.hits = hits;
        this.outs = outs;
        this.leftOnBase = leftOnBase;
        this.baseState = baseState;
        this.bases = bases.clone();
    }

    public int getRuns() {
        return runs;
    }

    public int getHits() {
        return hits;
    }

    public int getOuts() {
        return outs;
    }

    public int getLeftOnBase() {
        return leftOnBase;
    }

    public String getBaseState() {
        return baseState;
    }

    public boolean[] getBases() {
        return bases.clone();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InningSummary that = (InningSummary) o;
        return runs == that.runs && 
               hits == that.hits && 
               outs == that.outs && 
               leftOnBase == that.leftOnBase;
    }

    @Override
    public int hashCode() {
        return Objects.hash(runs, hits, outs, leftOnBase);
    }

    @Override
    public String toString() {
        return String.format("InningSummary{R=%d, H=%d, O=%d, LOB=%d, bases=%s}", 
                           runs, hits, outs, leftOnBase, baseState);
    }
}

