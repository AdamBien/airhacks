import static airhacks.hubtime.Requirement.Rn.R2_1;

import airhacks.hubtime.boundary.Hubtimes;

void main() {
    var expected = Set.of("San Francisco", "New York", "São Paulo", "London", "Frankfurt",
            "Dubai", "Mumbai", "Singapore", "Tokyo", "Sydney");
    var hubs = Hubtimes.showHubtimes(List.of(), Clock.systemUTC()).lines()
            .skip(1)
            .map(line -> line.split(" {2,}")[0])
            .toList();
    assert hubs.size() == 10 && expected.equals(Set.copyOf(hubs))
        : "%s — %s — expected %s but was %s".formatted(R2_1, R2_1.statement(), expected, hubs);
}
