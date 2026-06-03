package example

import grails.testing.mixin.integration.Integration
import spock.lang.Specification

@Integration
class BookDataAccessIntegrationSpec extends Specification {

    BookQueryService bookQueryService

    void "criteria and HQL queries run against a real database"() {
        given:
        Author author = Author.withTransaction {
            def existingAuthor = new Author(name: 'Integration Author', email: 'integration@example.com').save(flush: true, failOnError: true)
            new Book(title: 'Persistence Patterns', price: 29.99, author: existingAuthor).save(flush: true, failOnError: true)
            new Book(title: 'GORM Deep Dive', price: 34.50, author: existingAuthor).save(flush: true, failOnError: true)
            existingAuthor
        }

        expect:
        bookQueryService.findBooksByAuthorName('Integration').size() == 2
        bookQueryService.countBooksForAuthor(author.id) == 2L
        bookQueryService.findBooksWithMinPrice(30.00)*.title == ['GORM Deep Dive']
    }
}
