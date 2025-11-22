using System.Collections.Generic;
using System.Threading.Tasks;
using MHikeApp.Models;
using SQLite;

namespace MHikeApp.Data
{
    public class HikeDatabase
    {
        readonly SQLiteAsyncConnection _database;

        public HikeDatabase(string dbPath)
        {
            _database = new SQLiteAsyncConnection(dbPath);
            _database.CreateTableAsync<Hike>().Wait();
        }

        public Task<List<Hike>> GetHikesAsync()
        {
            return _database.Table<Hike>().ToListAsync();
        }

        public Task<Hike> GetHikeAsync(int id)
        {
            return _database.Table<Hike>()
                            .Where(i => i.ID == id)
                            .FirstOrDefaultAsync();
        }

        public Task<int> SaveHikeAsync(Hike hike)
        {
            if (hike.ID != 0)
            {
                return _database.UpdateAsync(hike);
            }
            else
            {
                return _database.InsertAsync(hike);
            }
        }

        public Task<int> DeleteHikeAsync(Hike hike)
        {
            return _database.DeleteAsync(hike);
        }
    }
}
