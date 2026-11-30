package tn.esprit.autoloc.service;

public interface IUpdateDeleteService<T, K> {

    T update(K id, T entity);

    void deleteById(K id);
}
