package coursehub.practice6.domain;

import coursehub.practice6.strings.CourseCode;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Objects;

public record CourseOffering(
        CourseCode code,
        CourseTitle title,
        Instant webinarStartsAt,
        ZoneId organizerZone,
        Money price,
        WebinarSeriesPlan seriesPlan) {

    public CourseOffering {
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(webinarStartsAt, "webinarStartsAt");
        Objects.requireNonNull(organizerZone, "organizerZone");
        Objects.requireNonNull(price, "price");
        Objects.requireNonNull(seriesPlan, "seriesPlan");
        if (!organizerZone.equals(seriesPlan.organizerZone())) {
            throw new IllegalArgumentException("Зона предложения должна совпадать с зоной плана занятий");
        }
    }
}
