using System;
using System.IO;
using Microsoft.Maui;
using Microsoft.Maui.Controls;
using MHikeApp.Data;

namespace MHikeApp
{
    public partial class App : Application
    {
        static HikeDatabase database;

        public static HikeDatabase Database
        {
            get
            {
                if (database == null)
                {
                    database = new HikeDatabase(Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData), "Hikes.db3"));
                }
                return database;
            }
        }

        public App()
        {
            InitializeComponent();

            MainPage = new NavigationPage(new MainPage());
        }
    }
}
