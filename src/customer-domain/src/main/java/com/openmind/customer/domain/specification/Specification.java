package com.openmind.customer.domain.specification;

/**
 * Minimal reimplementation of the specification pattern used by the original .NET domain
 * (which relied on the private {@code OpenMind.DDD.BuildingBlocks} package). Small enough
 * that pulling in an external dependency isn't warranted.
 */
public abstract class Specification<R, S> {

    public boolean isSatisfiedBy(S state) {
        return isNotSatisfiedBecause(state) == null;
    }

    public R whyIsNotSatisfiedBy(S state) {
        return isNotSatisfiedBecause(state);
    }

    protected abstract R isNotSatisfiedBecause(S state);
}
