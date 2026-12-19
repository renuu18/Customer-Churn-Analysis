package com.churn.analysis.dto;

public class CategoryChurnDto {

    private String category;
    private long totalCount;
    private long churnedCount;
    private long retainedCount;
    private double churnRate;

    public CategoryChurnDto() {
    }

    public CategoryChurnDto(String category, long totalCount, long churnedCount) {
        this.category = category;
        this.totalCount = totalCount;
        this.churnedCount = churnedCount;
        this.retainedCount = Math.max(0, totalCount - churnedCount);
        this.churnRate = totalCount > 0 ? Math.round(((double) churnedCount / totalCount * 100.0) * 100.0) / 100.0 : 0.0;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public long getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(long totalCount) {
        this.totalCount = totalCount;
    }

    public long getChurnedCount() {
        return churnedCount;
    }

    public void setChurnedCount(long churnedCount) {
        this.churnedCount = churnedCount;
    }

    public long getRetainedCount() {
        return retainedCount;
    }

    public void setRetainedCount(long retainedCount) {
        this.retainedCount = retainedCount;
    }

    public double getChurnRate() {
        return churnRate;
    }

    public void setChurnRate(double churnRate) {
        this.churnRate = churnRate;
    }
}
