using SQLite;

namespace MHikeApp.Models
{
    public class Hike
    {
        [PrimaryKey, AutoIncrement]
        public int ID { get; set; }
        public string Name { get; set; }
        public string Location { get; set; }
        public DateTime Date { get; set; }
        public bool ParkingAvailable { get; set; }
        public double Length { get; set; }
        public string Difficulty { get; set; }
        public string Description { get; set; }
        public string TrailCondition { get; set; }
        public string RecommendedGear { get; set; }
    }
}
