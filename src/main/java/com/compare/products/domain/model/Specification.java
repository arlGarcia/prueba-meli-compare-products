package com.compare.products.domain.model;

/**
 * A single attribute of a product.
 *
 * @param label        Human-readable name of the attribute (e.g. "RAM", "Battery Capacity").
 * @param value        The attribute value — can be a String, Number, or Boolean.
 * @param unit         Optional unit suffix (e.g. "GB", "mAh"). Null when not applicable.
 * @param isComparable When false, this spec is decorative (e.g. "Color") and is excluded
 *                     from the comparison matrix unless explicitly requested.
 */
public record Specification(
        String label,
        Object value,
        String unit,
        boolean isComparable
) {}
