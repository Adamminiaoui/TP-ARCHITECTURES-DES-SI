package tn.esprit.autoloc.service;

import java.util.List;

public interface IReadOnlyService<T, K> {

    T findById(K id);

    List<T> findAll();
}
