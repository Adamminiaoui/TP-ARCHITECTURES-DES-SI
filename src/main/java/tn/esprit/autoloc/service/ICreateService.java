package tn.esprit.autoloc.service;

public interface ICreateService<T> {

    boolean check(T entity, boolean isNew);

    T create(T entity);
}
