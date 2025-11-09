package com.example.library.repository;


import java.util.*;

public class BookSpecification {

    public static Specification<Book> getBookFilters(Map<String,String> filters) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            Filters.forEach( (key , value) -> {
			if(value!=null && !value.isEmpty()){
				predicates.add(criteriaBuilder.equal(root.getKey(key), value ));
			}
	    });

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
