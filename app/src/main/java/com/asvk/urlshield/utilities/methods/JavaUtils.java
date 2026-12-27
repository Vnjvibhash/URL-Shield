/*
 *
 *   Created by VnjVibhash on 2/21/24, 10:32 AM
 *   Copyright Ⓒ 2024. All rights reserved Ⓒ 2024 http://vivekajee.com/
 *   Last modified: 2026-12-27
 *
 *   Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file
 *   except in compliance with the License. You may obtain a copy of the License at
 *   http://www.apache.org/licenses/LICENS... Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 *    either express or implied. See the License for the specific language governing permissions and
 *    limitations under the License.
 * /
 */

package com.asvk.urlshield.utilities.methods;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/**
 * Generic Java utils.
 */
public interface JavaUtils {

    String sUTF_8 = StandardCharsets.UTF_8.name();

    /** Converts an iterator to a list */
    static <T> List<T> toList(Iterator<T> iterator) {
        var list = new ArrayList<T>();
        while (iterator.hasNext()) {
            list.add(iterator.next());
        }
        return list;
    }

    /** Maps each item in list to a new list */
    static <I, O> List<O> mapEach(List<I> list, Function<I, O> mapper) {
        var result = new ArrayList<O>();
        for (var i : list) {
            result.add(mapper.apply(i));
        }
        return result;
    }

    /**
     * Returns true iff none of the present elements fulfill the check. False if the
     * list is empty.
     */
    static <T> boolean nonePresentMatch(List<T> list, Function<T, Boolean> check) {
        if (list.isEmpty())
            return false;

        for (var element : list) {
            if (check.apply(element))
                return false;
        }
        return true;
    }

    /**
     * Returns true iff at least one of the elements fulfill the check (false if the
     * list is empty).
     */
    static <T> boolean anyMatch(List<T> list, Function<T, Boolean> check) {
        for (var element : list) {
            if (check.apply(element))
                return true;
        }
        return false;
    }

    /** Converts a string into a json object, returns empty on failure */
    static JSONObject toJson(String content) {
        try {
            return new JSONObject(content);
        } catch (JSONException e) {
            return new JSONObject();
        }
    }

    /**
     * Parses a JSONArray or a single element into a typed List.
     *
     * @throws ClassCastException if the values are not from type {@code T}
     */
    static <T> List<T> parseArrayOrElement(Object object, Class<T> className) throws ClassCastException, JSONException {
        var result = new ArrayList<T>();

        if (object instanceof JSONArray array) {
            for (var i = 0; i < array.length(); i++) {
                result.add(getAsOrCrash(array.get(i), className));
            }
        } else if (object != null) {
            result.add(getAsOrCrash(object, className));
        }

        return result;
    }

    /**
     * Returns the value as type {@code T} if possible, if not, throws a
     * ClassCastException
     */
    @SuppressWarnings("unchecked")
    static <T> T getAsOrCrash(Object object, Class<T> className) throws ClassCastException {
        if (className.isInstance(object)) {
            return (T) object;
        } else {
            throw new ClassCastException("Not of class " + className.getName());
        }
    }

    /** Clamps a value between two other values. */
    static int clamp(int min, int value, int max) {
        return min <= max ? Math.max(min, Math.min(value, max)) : clamp(max, value, min);
    }

    /**
     * Applies a filter to both strings to check if all words of keywords are in
     * body.
     * The order does not matter.
     */
    static boolean containsWords(String body, String keywords) {
        UnaryOperator<String> filter = s -> s.toUpperCase(Locale.ROOT).replaceAll("[\\s-_]+", " ");
        var words = filter.apply(keywords).split(" ");
        body = filter.apply(body);
        for (var str : words) {
            if (!body.contains(str)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Takes the [limit] last lines of a [text], separated by [delimiter].
     */
    static String limitLines(String text, char delimiter, int limit) {
        if (limit <= 0 || text.isEmpty())
            return "";

        var i = text.length() - 1;
        var lines = 0;
        while (i >= 0 && lines < limit) {
            if (text.charAt(i) == delimiter)
                lines++;
            i--;
        }
        if (lines >= limit)
            text = text.substring(i + 2);
        return text;
    }

    /** Removes elements from a collection matching a predicate */
    static <E> void removeIf(Collection<E> collection, Function<E, Boolean> predicate) {
        var iterator = collection.iterator();
        while (iterator.hasNext())
            if (predicate.apply(iterator.next()))
                iterator.remove();
    }

    /**
     * Returns the object, or default if null
     */
    static <T> T valueOrDefault(T value, T defaultValue) {
        return value == null ? defaultValue : value;
    }

    /**
     * if the element is present in the list, removes it; if not, adds it
     */
    static <E> void toggleContains(Collection<E> list, E element) {
        if (list.contains(element))
            list.remove(element);
        else
            list.add(element);
    }

    @FunctionalInterface
    interface Consumer<T> {
        void accept(T t);
    }

    @FunctionalInterface
    interface BiConsumer<T, U> {
        void accept(T t, U u);
    }

    @FunctionalInterface
    interface Supplier<T> {
        T get();
    }

    @FunctionalInterface
    interface Function<T, R> {
        R apply(T t);
    }

    @FunctionalInterface
    interface UnaryOperator<T> extends Function<T, T> {
    }

    /** Negates a boolean Function */
    static <T> Function<T, Boolean> negate(Function<T, Boolean> function) {
        return t -> !function.apply(t);
    }
}
