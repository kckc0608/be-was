package db;

import java.time.LocalDateTime;

public record SessionRecord(
        LocalDateTime expiredTime,
        String userId
) {}
