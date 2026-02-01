package cz.cvut.fel.ear.dao;

import cz.cvut.fel.ear.model.Author;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AuthorDao extends BaseDao<Author> {
    protected AuthorDao() {
        super(Author.class);
    }

    public Author findByFullName(String firstName, String lastName) {
        List<Author> results = em.createNamedQuery("Author.findByFullName", Author.class)
                .setParameter("firstName", firstName)
                .setParameter("lastName", lastName)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }
}
