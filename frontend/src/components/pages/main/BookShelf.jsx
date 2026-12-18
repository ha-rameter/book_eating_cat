import BookCard from './BookCard';

function BookShelf({ title, sub, books, onSelect }) {
  if (!books || books.length === 0) return null;

  return (
    <section className="section book-shelf">
      <div className="section-head">
        <h2 className="section-title">
          {title} {sub && <small>{sub}</small>}
        </h2>
      </div>
      <div className="grid">
        {books.map((book) => (
          <BookCard key={book.id} book={book} onSelect={onSelect} />
        ))}
      </div>
    </section>
  );
}

export default BookShelf;
