package au.edu.sydney.uni.trackerbackend.dto;

public record CategoryRes(
    Long id,
    String name,
    String icon,
    boolean preset,
    boolean isActive
) { }
